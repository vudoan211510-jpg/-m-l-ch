package com.example.amlich;

import java.util.Calendar;
import java.util.TimeZone;

/** Thuật toán âm lịch của Hồ Ngọc Đức, múi giờ Việt Nam (UTC+7). */
public class LunarCalendar {
    public static final double TZ = 7.0;
    public static final TimeZone VN = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    private static final String[] CAN = {"Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"};
    private static final String[] CHI = {"Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"};

    public static class Lunar {
        public int day, month, year;
        public boolean leap;
    }

    private static int INT(double d) {
        return (int) Math.floor(d);
    }

    public static int jdFromDate(int dd, int mm, int yy) {
        int a = INT((14 - mm) / 12.0);
        int y = yy + 4800 - a;
        int m = mm + 12 * a - 3;
        int jd = dd + INT((153 * m + 2) / 5.0) + 365 * y + INT(y / 4.0) - INT(y / 100.0) + INT(y / 400.0) - 32045;
        if (jd < 2299161) {
            jd = dd + INT((153 * m + 2) / 5.0) + 365 * y + INT(y / 4.0) - 32083;
        }
        return jd;
    }

    /** Trả về {ngày, tháng, năm} */
    public static int[] jdToDate(int jd) {
        int b, c;
        if (jd > 2299160) {
            int a = jd + 32044;
            b = INT((4 * a + 3) / 146097.0);
            c = a - INT((b * 146097.0) / 4);
        } else {
            b = 0;
            c = jd + 32082;
        }
        int d = INT((4 * c + 3) / 1461.0);
        int e = c - INT((1461.0 * d) / 4);
        int m = INT((5 * e + 2) / 153.0);
        int day = e - INT((153 * m + 2) / 5.0) + 1;
        int month = m + 3 - 12 * INT(m / 10.0);
        int year = b * 100 + d - 4800 + INT(m / 10.0);
        return new int[]{day, month, year};
    }

    private static double newMoon(int k) {
        double T = k / 1236.85;
        double T2 = T * T;
        double T3 = T2 * T;
        double dr = Math.PI / 180;
        double Jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * T2 - 0.000000155 * T3;
        Jd1 = Jd1 + 0.00033 * Math.sin((166.56 + 132.87 * T - 0.009173 * T2) * dr);
        double M = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3;
        double Mpr = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3;
        double F = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3;
        double C1 = (0.1734 - 0.000393 * T) * Math.sin(M * dr) + 0.0021 * Math.sin(2 * dr * M);
        C1 = C1 - 0.4068 * Math.sin(Mpr * dr) + 0.0161 * Math.sin(dr * 2 * Mpr);
        C1 = C1 - 0.0004 * Math.sin(dr * 3 * Mpr);
        C1 = C1 + 0.0104 * Math.sin(dr * 2 * F) - 0.0051 * Math.sin(dr * (M + Mpr));
        C1 = C1 - 0.0074 * Math.sin(dr * (M - Mpr)) + 0.0004 * Math.sin(dr * (2 * F + M));
        C1 = C1 - 0.0004 * Math.sin(dr * (2 * F - M)) - 0.0006 * Math.sin(dr * (2 * F + Mpr));
        C1 = C1 + 0.0010 * Math.sin(dr * (2 * F - Mpr)) + 0.0005 * Math.sin(dr * (2 * Mpr + M));
        double deltat;
        if (T < -11) {
            deltat = 0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3;
        } else {
            deltat = -0.000278 + 0.000265 * T + 0.000262 * T2;
        }
        return Jd1 + C1 - deltat;
    }

    private static int getNewMoonDay(int k) {
        return INT(newMoon(k) + 0.5 + TZ / 24);
    }

    private static double sunLongitude(double jdn) {
        double T = (jdn - 2451545.0) / 36525;
        double T2 = T * T;
        double dr = Math.PI / 180;
        double M = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2;
        double L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2;
        double DL = (1.914600 - 0.004817 * T - 0.000014 * T2) * Math.sin(dr * M);
        DL = DL + (0.019993 - 0.000101 * T) * Math.sin(dr * 2 * M) + 0.000290 * Math.sin(dr * 3 * M);
        double L = L0 + DL;
        double omega = 125.04 - 1934.136 * T;
        L = L - 0.00569 - 0.00478 * Math.sin(omega * dr);
        L = L * dr;
        L = L - Math.PI * 2 * INT(L / (Math.PI * 2));
        return L;
    }

    private static int getSunLongitude(int dayNumber) {
        return INT(sunLongitude(dayNumber - 0.5 - TZ / 24) / Math.PI * 6);
    }

    private static int getLunarMonth11(int yy) {
        int off = jdFromDate(31, 12, yy) - 2415021;
        int k = INT(off / 29.530588853);
        int nm = getNewMoonDay(k);
        int sunLong = getSunLongitude(nm);
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1);
        }
        return nm;
    }

    private static int getLeapMonthOffset(int a11) {
        int k = INT((a11 - 2415021.076998695) / 29.530588853 + 0.5);
        int last;
        int i = 1;
        int arc = getSunLongitude(getNewMoonDay(k + i));
        do {
            last = arc;
            i++;
            arc = getSunLongitude(getNewMoonDay(k + i));
        } while (arc != last && i < 14);
        return i - 1;
    }

    /** Đổi ngày Julian (dương lịch) sang âm lịch. */
    public static Lunar fromJd(int dayNumber) {
        int yy = jdToDate(dayNumber)[2];
        int k = INT((dayNumber - 2415021.076998695) / 29.530588853);
        int monthStart = getNewMoonDay(k + 1);
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k);
        }
        int a11 = getLunarMonth11(yy);
        int b11 = a11;
        int lunarYear;
        if (a11 >= monthStart) {
            lunarYear = yy;
            a11 = getLunarMonth11(yy - 1);
        } else {
            lunarYear = yy + 1;
            b11 = getLunarMonth11(yy + 1);
        }
        int lunarDay = dayNumber - monthStart + 1;
        int diff = INT((monthStart - a11) / 29.0);
        boolean leap = false;
        int lunarMonth = diff + 11;
        if (b11 - a11 > 365) {
            int leapDiff = getLeapMonthOffset(a11);
            if (diff >= leapDiff) {
                lunarMonth = diff + 10;
                if (diff == leapDiff) leap = true;
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12;
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1;
        Lunar l = new Lunar();
        l.day = lunarDay;
        l.month = lunarMonth;
        l.year = lunarYear;
        l.leap = leap;
        return l;
    }

    /** Ngày Julian của mùng 1 một tháng âm lịch, hoặc -1 nếu không tồn tại. */
    public static int monthStartJd(int month, int year, boolean leap) {
        int a11, b11;
        if (month < 11) {
            a11 = getLunarMonth11(year - 1);
            b11 = getLunarMonth11(year);
        } else {
            a11 = getLunarMonth11(year);
            b11 = getLunarMonth11(year + 1);
        }
        int k = INT(0.5 + (a11 - 2415021.076998695) / 29.530588853);
        int off = month - 11;
        if (off < 0) off += 12;
        if (b11 - a11 > 365) {
            int leapOff = getLeapMonthOffset(a11);
            int leapMonth = leapOff - 2;
            if (leapMonth < 0) leapMonth += 12;
            if (leap && month != leapMonth) return -1;
            else if (leap || off >= leapOff) off += 1;
        } else if (leap) {
            return -1;
        }
        return getNewMoonDay(k + off);
    }

    /** Số ngày của tháng (29 hoặc 30) khi biết ngày Julian của mùng 1. */
    public static int monthLength(int startJd) {
        Lunar l = fromJd(startJd + 29);
        return l.day == 1 ? 29 : 30;
    }

    /** Ngày Julian của ngày/tháng âm lịch (tháng thường) trong năm âm lịch cho trước, -1 nếu không có. */
    public static int eventJd(int day, int month, int year) {
        int start = monthStartJd(month, year, false);
        if (start < 0) return -1;
        if (day > monthLength(start)) return -1;
        return start + day - 1;
    }

    public static int todayJd() {
        Calendar c = Calendar.getInstance(VN);
        return jdFromDate(c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR));
    }

    public static long millis(int jd, int hour, int minute) {
        int[] d = jdToDate(jd);
        Calendar c = Calendar.getInstance(VN);
        c.clear();
        c.set(d[2], d[1] - 1, d[0], hour, minute, 0);
        return c.getTimeInMillis();
    }

    public static String yearName(int year) {
        return CAN[((year + 6) % 10 + 10) % 10] + " " + CHI[((year + 8) % 12 + 12) % 12];
    }

    /** Tên lễ truyền thống theo âm lịch, hoặc null. */
    public static String holiday(int day, int month, boolean leap) {
        if (leap) return null;
        switch (month * 100 + day) {
            case 101: return "Tết Nguyên Đán";
            case 115: return "Tết Nguyên Tiêu (Rằm tháng Giêng)";
            case 310: return "Giỗ Tổ Hùng Vương";
            case 415: return "Lễ Phật Đản";
            case 505: return "Tết Đoan Ngọ";
            case 715: return "Lễ Vu Lan";
            case 815: return "Tết Trung Thu";
            case 1223: return "Ông Công Ông Táo";
            default: return null;
        }
    }
}
