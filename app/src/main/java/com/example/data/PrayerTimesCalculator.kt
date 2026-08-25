package com.example.data

import com.example.model.PrayerTimesData
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

object PrayerTimesCalculator {

    data class District(
        val name: String,
        val lat: Double,
        val lng: Double,
        val timeZone: Double = 6.0
    )

    val districts = listOf(
        District("ঢাকা", 23.8103, 90.4125),
        District("চট্টগ্রাম", 22.3569, 91.7832),
        District("সিলেট", 24.8949, 91.8687),
        District("রাজশাহী", 24.3636, 88.6241),
        District("খুলনা", 22.8456, 89.5403),
        District("বরিশাল", 22.7010, 90.3535),
        District("রংপুর", 25.7439, 89.2752),
        District("ময়মনসিংহ", 24.7471, 90.4203),
        District("কুমিল্লা", 23.4607, 91.1809),
        District("বগুড়া", 24.8465, 89.3777),
        District("দিনাজপুর", 25.6217, 88.6354),
        District("কক্সবাজার", 21.4272, 92.0058),
        District("গাজীপুর", 24.0023, 90.4267),
        District("নারায়ণগঞ্জ", 23.6238, 90.5000),
        District("যশোর", 23.1664, 89.2081),
        District("পাবনা", 24.0118, 89.2559)
    )

    fun getPrayerTimes(districtName: String = "ঢাকা", date: Date = Date()): PrayerTimesData {
        val dist = districts.find { it.name == districtName } ?: districts[0]

        val cal = Calendar.getInstance().apply { time = date }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val year = cal.get(Calendar.YEAR)

        // Solar Declination & Equation of time
        val b = 2 * Math.PI * (dayOfYear - 81) / 365.0
        val eqTime = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b) // in minutes
        val declination = 23.45 * sin(2 * Math.PI * (284 + dayOfYear) / 365.0) // degrees

        val latRad = Math.toRadians(dist.lat)
        val decRad = Math.toRadians(declination)

        // Solar Noon in UTC hours
        val noonUtc = 12.0 - (dist.lng / 15.0) - (eqTime / 60.0)
        val noonLocal = noonUtc + dist.timeZone

        // Calculation angles for Karachi method (Fajr: 18 deg, Isha: 18 deg)
        val fajrHourAngle = hourAngle(-18.0, latRad, decRad)
        val sunriseHourAngle = hourAngle(-0.833, latRad, decRad)
        val asrAngle = -Math.toDegrees(atan(1.0 / (2.0 + tan(abs(latRad - decRad))))) // Hanafi shadow factor 2
        val asrHourAngle = hourAngle(asrAngle, latRad, decRad)
        val ishaHourAngle = hourAngle(-18.0, latRad, decRad)

        val fajrTime = noonLocal - (fajrHourAngle / 15.0)
        val sunriseTime = noonLocal - (sunriseHourAngle / 15.0)
        val ishraqTime = sunriseTime + 0.25 // ~15 min after sunrise
        val dhuhrTime = noonLocal + (4.0 / 60.0) // 4 min buffer
        val asrTime = noonLocal + (asrHourAngle / 15.0)
        val sunsetTime = noonLocal + (sunriseHourAngle / 15.0)
        val maghribTime = sunsetTime + (3.0 / 60.0) // 3 min after sunset
        val ishaTime = noonLocal + (ishaHourAngle / 15.0)
        val sehriEndTime = fajrTime - (8.0 / 60.0) // 8 min before Fajr

        val tahajjudTime = fajrTime - 1.5 // 1h 30m before Fajr

        val sdf = SimpleDateFormat("dd MMMM, yyyy", Locale("bn", "BD"))
        val gregorianFormatted = convertToBanglaDigits(sdf.format(date))

        // Approximate Hijri date
        val hijriFormatted = getApproxHijriDate(date)

        val fajrStr = formatDecimalTime(fajrTime)
        val sunriseStr = formatDecimalTime(sunriseTime)
        val ishraqStr = formatDecimalTime(ishraqTime)
        val dhuhrStr = formatDecimalTime(dhuhrTime)
        val asrStr = formatDecimalTime(asrTime)
        val maghribStr = formatDecimalTime(maghribTime)
        val ishaStr = formatDecimalTime(ishaTime)
        val tahajjudStr = formatDecimalTime(tahajjudTime)
        val sehriStr = formatDecimalTime(sehriEndTime)
        val iftarStr = formatDecimalTime(maghribTime)

        // Find next prayer and remaining time
        val (nextName, remaining) = calculateNextPrayer(
            currentDecimal = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0,
            fajr = fajrTime,
            dhuhr = dhuhrTime,
            asr = asrTime,
            maghrib = maghribTime,
            isha = ishaTime
        )

        return PrayerTimesData(
            district = dist.name,
            dateGregorian = gregorianFormatted,
            dateHijri = hijriFormatted,
            fajr = fajrStr,
            sunrise = sunriseStr,
            ishraq = ishraqStr,
            dhuhr = dhuhrStr,
            asr = asrStr,
            maghrib = maghribStr,
            isha = ishaStr,
            tahajjud = tahajjudStr,
            sehriEnd = sehriStr,
            iftar = iftarStr,
            nextPrayerName = nextName,
            nextPrayerRemaining = remaining
        )
    }

    private fun hourAngle(altitudeDeg: Double, latRad: Double, decRad: Double): Double {
        val altRad = Math.toRadians(altitudeDeg)
        val cosHA = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        val clamped = cosHA.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped))
    }

    private fun formatDecimalTime(decimalHours: Double): String {
        var h = decimalHours.toInt() % 24
        if (h < 0) h += 24
        val m = ((decimalHours - floor(decimalHours)) * 60.0).roundToInt() % 60
        val isPm = h >= 12
        val h12 = if (h == 0) 12 else if (h > 12) h - 12 else h
        val period = if (isPm) "অপরাহ্ন" else "পূর্বাহ্ন"
        return "${convertToBanglaDigits(h12.toString())}:${convertToBanglaDigits(m.toString().padStart(2, '0'))}"
    }

    private fun calculateNextPrayer(
        currentDecimal: Double,
        fajr: Double,
        dhuhr: Double,
        asr: Double,
        maghrib: Double,
        isha: Double
    ): Pair<String, String> {
        val list = listOf(
            "ফজর" to fajr,
            "যোহর" to dhuhr,
            "আসর" to asr,
            "মাগরিব" to maghrib,
            "এশা" to isha
        )

        for ((name, time) in list) {
            if (currentDecimal < time) {
                val diffHours = time - currentDecimal
                val h = diffHours.toInt()
                val m = ((diffHours - h) * 60).toInt()
                val timeStr = if (h > 0) "${convertToBanglaDigits(h.toString())} ঘণ্টা ${convertToBanglaDigits(m.toString())} মিনিট বাকি"
                else "${convertToBanglaDigits(m.toString())} মিনিট বাকি"
                return name to timeStr
            }
        }

        // If after Isha, next is Fajr tomorrow
        val diffHours = (fajr + 24.0) - currentDecimal
        val h = diffHours.toInt()
        val m = ((diffHours - h) * 60).toInt()
        val timeStr = "${convertToBanglaDigits(h.toString())} ঘণ্টা ${convertToBanglaDigits(m.toString())} মিনিট বাকি"
        return "ফজর" to timeStr
    }

    fun convertToBanglaDigits(input: String): String {
        val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val sb = StringBuilder()
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun getApproxHijriDate(date: Date): String {
        // Approximate Hijri conversion algorithm
        val cal = Calendar.getInstance().apply { time = date }
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val y = cal.get(Calendar.YEAR)

        // Hijri month names in Bengali
        val hijriMonths = listOf(
            "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানী", "জমাদিউল আউয়াল",
            "জমাদিউস সানী", "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ্জ"
        )
        // Approximate calculation for current era (1447-1448 AH)
        val hijriYear = (y - 622) + ((y - 622) / 32)
        val hijriMonthIndex = (m + 5) % 12
        val hijriDay = ((d + 14) % 30) + 1

        return "${convertToBanglaDigits(hijriDay.toString())} ${hijriMonths[hijriMonthIndex]}, ${convertToBanglaDigits(hijriYear.toString())} হিজরি"
    }
}
