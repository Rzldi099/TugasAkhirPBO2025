package com.eventmanagement.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;

/**
 * Utility class untuk manipulasi tanggal
 */
public class DateHelper {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    // Method untuk parse string ke Date
    public static Date parseDate(String dateString) {
        try {
            return DATE_FORMAT.parse(dateString);
        } catch (ParseException e) {
            System.out.println("Format tanggal salah. Gunakan format: YYYY-MM-DD");
            return new Date(); // Return tanggal sekarang sebagai fallback
        }
    }
    
    // Method untuk format Date ke string
    public static String formatDate(Date date) {
        return DATE_FORMAT.format(date);
    }
    
    // Method untuk format Date dengan waktu
    public static String formatDateTime(Date date) {
        return DATE_TIME_FORMAT.format(date);
    }
    
    // Method untuk menambah hari ke tanggal
    public static Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_YEAR, days);
        return calendar.getTime();
    }
    
    // Method untuk menghitung selisih hari antara dua tanggal
    public static int daysBetween(Date startDate, Date endDate) {
        long diff = endDate.getTime() - startDate.getTime();
        return (int) (diff / (1000 * 60 * 60 * 24));
    }
    
    // Method untuk mengecek apakah tanggal sudah lewat
    public static boolean isDatePassed(Date date) {
        Date now = new Date();
        return date.before(now);
    }
    
    // Method untuk mengecek apakah tanggal valid untuk event (minimal 7 hari dari sekarang)
    public static boolean isValidEventDate(Date eventDate) {
        Date now = new Date();
        Date minDate = addDays(now, 7);
        return !eventDate.before(minDate);
    }
    
    // Method untuk mendapatkan tanggal sekarang dalam format string
    public static String getCurrentDateString() {
        return formatDate(new Date());
    }
    
    // Method untuk mendapatkan waktu sekarang dalam format string
    public static String getCurrentDateTimeString() {
        return formatDateTime(new Date());
    }
}