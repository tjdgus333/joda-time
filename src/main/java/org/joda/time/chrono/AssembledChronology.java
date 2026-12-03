/*
 *  Copyright 2001-2005 Stephen Colebourne
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.joda.time.chrono;

import java.io.IOException;
import java.io.ObjectInputStream;

import org.joda.time.Chronology;
import org.joda.time.DateTimeField;
import org.joda.time.DateTimeZone;
import org.joda.time.DurationField;

/**
 * Abstract Chronology that enables chronologies to be assembled from
 * a container of fields.
 * <p>
 * AssembledChronology is thread-safe and immutable.
 *
 * @author Brian S O'Neill
 * @since 1.0
 */
public abstract class AssembledChronology extends BaseChronology {

    private static final long serialVersionUID = -6728465968995518215L;

    private final Chronology iBase;
    private final Object iParam;

    private transient DurationField iMillis;
    private transient DurationField iSeconds;
    private transient DurationField iMinutes;
    private transient DurationField iHours;
    private transient DurationField iHalfdays;

    private transient DurationField iDays;
    private transient DurationField iWeeks;
    private transient DurationField iWeekyears;
    private transient DurationField iMonths;
    private transient DurationField iYears;
    private transient DurationField iCenturies;
    private transient DurationField iEras;

    private transient DateTimeField iMillisOfSecond;
    private transient DateTimeField iMillisOfDay;
    private transient DateTimeField iSecondOfMinute;
    private transient DateTimeField iSecondOfDay;
    private transient DateTimeField iMinuteOfHour;
    private transient DateTimeField iMinuteOfDay;
    private transient DateTimeField iHourOfDay;
    private transient DateTimeField iClockhourOfDay;
    private transient DateTimeField iHourOfHalfday;
    private transient DateTimeField iClockhourOfHalfday;
    private transient DateTimeField iHalfdayOfDay;

    private transient DateTimeField iDayOfWeek;
    private transient DateTimeField iDayOfMonth;
    private transient DateTimeField iDayOfYear;
    private transient DateTimeField iWeekOfWeekyear;
    private transient DateTimeField iWeekyear;
    private transient DateTimeField iWeekyearOfCentury;
    private transient DateTimeField iMonthOfYear;
    private transient DateTimeField iYear;
    private transient DateTimeField iYearOfEra;
    private transient DateTimeField iYearOfCentury;
    private transient DateTimeField iCenturyOfEra;
    private transient DateTimeField iEra;

    // Bit set determines which base fields are used
    // bit 1 set: hourOfDay, minuteOfHour, secondOfMinute, and millisOfSecond fields
    // bit 2 set: millisOfDayField
    // bit 3 set: year, monthOfYear, and dayOfMonth fields
    private transient int iBaseFlags;

    /**
     * Constructor calls the assemble method, enabling subclasses to define its
     * supported fields. If a base chronology is supplied, the field set
     * initially contains references to each base chronology field.
     * <p>
     * Other methods in this class will delegate to the base chronology, if it
     * can be determined that the base chronology will produce the same results
     * as AbstractChronology.
     *
     * @param base optional base chronology to copy initial fields from
     * @param param optional param object available for assemble method
     */
    protected AssembledChronology(Chronology base, Object param) {
        iBase = base;
        iParam = param;
        setFields();
    }

    @Override
    public DateTimeZone getZone() {
        Chronology base;
        if ((base = iBase) != null) {
            return base.getZone();
        }
        return null;
    }

    @Override
    public long getDateTimeMillis(int year, int monthOfYear, int dayOfMonth,
                                  int millisOfDay)
        throws IllegalArgumentException
    {
        Chronology base;
        if ((base = iBase) != null && (iBaseFlags & 6) == 6) {
            // Only call specialized implementation if applicable fields are the same.
            return base.getDateTimeMillis(year, monthOfYear, dayOfMonth, millisOfDay);
        }
        return super.getDateTimeMillis(year, monthOfYear, dayOfMonth, millisOfDay);
    }

    @Override
    public long getDateTimeMillis(int year, int monthOfYear, int dayOfMonth,
                                  int hourOfDay, int minuteOfHour,
                                  int secondOfMinute, int millisOfSecond)
        throws IllegalArgumentException
    {
        Chronology base;
        if ((base = iBase) != null && (iBaseFlags & 5) == 5) {
            // Only call specialized implementation if applicable fields are the same.
            return base.getDateTimeMillis(year, monthOfYear, dayOfMonth,
                                          hourOfDay, minuteOfHour, secondOfMinute, millisOfSecond);
        }
        return super.getDateTimeMillis(year, monthOfYear, dayOfMonth,
                                       hourOfDay, minuteOfHour, secondOfMinute, millisOfSecond);
    }

    @Override
    public long getDateTimeMillis(long instant,
                                  int hourOfDay, int minuteOfHour,
                                  int secondOfMinute, int millisOfSecond)
        throws IllegalArgumentException
    {
        Chronology base;
        if ((base = iBase) != null && (iBaseFlags & 1) == 1) {
            // Only call specialized implementation if applicable fields are the same.
            return base.getDateTimeMillis
                (instant, hourOfDay, minuteOfHour, secondOfMinute, millisOfSecond);
        }
        return super.getDateTimeMillis
            (instant, hourOfDay, minuteOfHour, secondOfMinute, millisOfSecond);
    }

    @Override
    public final DurationField millis() {
        return iMillis;
    }

    @Override
    public final DateTimeField millisOfSecond() {
        return iMillisOfSecond;
    }

    @Override
    public final DateTimeField millisOfDay() {
        return iMillisOfDay;
    }

    @Override
    public final DurationField seconds() {
        return iSeconds;
    }

    @Override
    public final DateTimeField secondOfMinute() {
        return iSecondOfMinute;
    }

    @Override
    public final DateTimeField secondOfDay() {
        return iSecondOfDay;
    }

    @Override
    public final DurationField minutes() {
        return iMinutes;
    }

    @Override
    public final DateTimeField minuteOfHour() {
        return iMinuteOfHour;
    }

    @Override
    public final DateTimeField minuteOfDay() {
        return iMinuteOfDay;
    }

    @Override
    public final DurationField hours() {
        return iHours;
    }

    @Override
    public final DateTimeField hourOfDay() {
        return iHourOfDay;
    }

    @Override
    public final DateTimeField clockhourOfDay() {
        return iClockhourOfDay;
    }

    @Override
    public final DurationField halfdays() {
        return iHalfdays;
    }

    @Override
    public final DateTimeField hourOfHalfday() {
        return iHourOfHalfday;
    }

    @Override
    public final DateTimeField clockhourOfHalfday() {
        return iClockhourOfHalfday;
    }

    @Override
    public final DateTimeField halfdayOfDay() {
        return iHalfdayOfDay;
    }

    @Override
    public final DurationField days() {
        return iDays;
    }

    @Override
    public final DateTimeField dayOfWeek() {
        return iDayOfWeek;
    }

    @Override
    public final DateTimeField dayOfMonth() {
        return iDayOfMonth;
    }

    @Override
    public final DateTimeField dayOfYear() {
        return iDayOfYear;
    }

    @Override
    public final DurationField weeks() {
        return iWeeks;
    }

    @Override
    public final DateTimeField weekOfWeekyear() {
        return iWeekOfWeekyear;
    }

    @Override
    public final DurationField weekyears() {
        return iWeekyears;
    }

    @Override
    public final DateTimeField weekyear() {
        return iWeekyear;
    }

    @Override
    public final DateTimeField weekyearOfCentury() {
        return iWeekyearOfCentury;
    }

    @Override
    public final DurationField months() {
        return iMonths;
    }

    @Override
    public final DateTimeField monthOfYear() {
        return iMonthOfYear;
    }

    @Override
    public final DurationField years() {
        return iYears;
    }

    @Override
    public final DateTimeField year() {
        return iYear;
    }

    @Override
    public final DateTimeField yearOfEra() {
        return iYearOfEra;
    }

    @Override
    public final DateTimeField yearOfCentury() {
        return iYearOfCentury;
    }

    @Override
    public final DurationField centuries() {
        return iCenturies;
    }

    @Override
    public final DateTimeField centuryOfEra() {
        return iCenturyOfEra;
    }

    @Override
    public final DurationField eras() {
        return iEras;
    }

    @Override
    public final DateTimeField era() {
        return iEra;
    }

    /**
     * Invoked by the constructor and after deserialization to allow subclasses
     * to define all of its supported fields. All unset fields default to
     * unsupported instances.
     *
     * @param fields container of fields
     */
    protected abstract void assemble(Fields fields);

    /**
     * Returns the same base chronology as passed into the constructor.
     * 
     * @return the base chronology
     */
    protected final Chronology getBase() {
        return iBase;
    }

    /**
     * Returns the same param object as passed into the constructor.
     * 
     * @return the object parameter
     */
    protected final Object getParam() {
        return iParam;
    }

    private void setFields() {
        Fields fields = new Fields();
        if (iBase != null) {
            fields.copyFieldsFrom(iBase);
        }
        assemble(fields);

        iMillis = fields.millis != null ? fields.millis : super.millis();
        iSeconds = fields.seconds != null ? fields.seconds : super.seconds();
        iMinutes = fields.minutes != null ? fields.minutes : super.minutes();
        iHours = fields.hours != null ? fields.hours : super.hours();
        iHalfdays = fields.halfdays != null ? fields.halfdays : super.halfdays();
        iDays = fields.days != null ? fields.days : super.days();
        iWeeks = fields.weeks != null ? fields.weeks : super.weeks();
        iWeekyears = fields.weekyears != null ? fields.weekyears : super.weekyears();
        iMonths = fields.months != null ? fields.months : super.months();
        iYears = fields.years != null ? fields.years : super.years();
        iCenturies = fields.centuries != null ? fields.centuries : super.centuries();
        iEras = fields.eras != null ? fields.eras : super.eras();

        iMillisOfSecond = fields.millisOfSecond != null ? fields.millisOfSecond : super.millisOfSecond();
        iMillisOfDay = fields.millisOfDay != null ? fields.millisOfDay : super.millisOfDay();
        iSecondOfMinute = fields.secondOfMinute != null ? fields.secondOfMinute : super.secondOfMinute();
        iSecondOfDay = fields.secondOfDay != null ? fields.secondOfDay : super.secondOfDay();
        iMinuteOfHour = fields.minuteOfHour != null ? fields.minuteOfHour : super.minuteOfHour();
        iMinuteOfDay = fields.minuteOfDay != null ? fields.minuteOfDay : super.minuteOfDay();
        iHourOfDay = fields.hourOfDay != null ? fields.hourOfDay : super.hourOfDay();
        iClockhourOfDay = fields.clockhourOfDay != null ? fields.clockhourOfDay : super.clockhourOfDay();
        iHourOfHalfday = fields.hourOfHalfday != null ? fields.hourOfHalfday : super.hourOfHalfday();
        iClockhourOfHalfday = fields.clockhourOfHalfday != null
                ? fields.clockhourOfHalfday : super.clockhourOfHalfday();
        iHalfdayOfDay = fields.halfdayOfDay != null ? fields.halfdayOfDay : super.halfdayOfDay();
        iDayOfWeek = fields.dayOfWeek != null ? fields.dayOfWeek : super.dayOfWeek();
        iDayOfMonth = fields.dayOfMonth != null ? fields.dayOfMonth : super.dayOfMonth();
        iDayOfYear = fields.dayOfYear != null ? fields.dayOfYear : super.dayOfYear();
        iWeekOfWeekyear = fields.weekOfWeekyear != null ? fields.weekOfWeekyear : super.weekOfWeekyear();
        iWeekyear = fields.weekyear != null ? fields.weekyear : super.weekyear();
        iWeekyearOfCentury = fields.weekyearOfCentury != null
                ? fields.weekyearOfCentury : super.weekyearOfCentury();
        iMonthOfYear = fields.monthOfYear != null ? fields.monthOfYear : super.monthOfYear();
        iYear = fields.year != null ? fields.year : super.year();
        iYearOfEra = fields.yearOfEra != null ? fields.yearOfEra : super.yearOfEra();
        iYearOfCentury = fields.yearOfCentury != null ? fields.yearOfCentury : super.yearOfCentury();
        iCenturyOfEra = fields.centuryOfEra != null ? fields.centuryOfEra : super.centuryOfEra();
        iEra = fields.era != null ? fields.era : super.era();

        int flags;
        if (iBase == null) {
            flags = 0;
        } else {
            flags =
                    ((iHourOfDay == iBase.hourOfDay()
                            && iMinuteOfHour == iBase.minuteOfHour()
                            && iSecondOfMinute == iBase.secondOfMinute()
                            && iMillisOfSecond == iBase.millisOfSecond()) ? 1 : 0)
                    | ((iMillisOfDay == iBase.millisOfDay()) ? 2 : 0)
                    | ((iYear == iBase.year()
                            && iMonthOfYear == iBase.monthOfYear()
                            && iDayOfMonth == iBase.dayOfMonth()) ? 4 : 0);
        }

        iBaseFlags = flags;
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        setFields();
    }

    /**
     * A container of fields used for assembling a chronology.
     */
    public static final class Fields {
        public DurationField millis;
        public DurationField seconds;
        public DurationField minutes;
        public DurationField hours;
        public DurationField halfdays;
    
        public DurationField days;
        public DurationField weeks;
        public DurationField weekyears;
        public DurationField months;
        public DurationField years;
        public DurationField centuries;
        public DurationField eras;
    
        public DateTimeField millisOfSecond;
        public DateTimeField millisOfDay;
        public DateTimeField secondOfMinute;
        public DateTimeField secondOfDay;
        public DateTimeField minuteOfHour;
        public DateTimeField minuteOfDay;
        public DateTimeField hourOfDay;
        public DateTimeField clockhourOfDay;
        public DateTimeField hourOfHalfday;
        public DateTimeField clockhourOfHalfday;
        public DateTimeField halfdayOfDay;
    
        public DateTimeField dayOfWeek;
        public DateTimeField dayOfMonth;
        public DateTimeField dayOfYear;
        public DateTimeField weekOfWeekyear;
        public DateTimeField weekyear;
        public DateTimeField weekyearOfCentury;
        public DateTimeField monthOfYear;
        public DateTimeField year;
        public DateTimeField yearOfEra;
        public DateTimeField yearOfCentury;
        public DateTimeField centuryOfEra;
        public DateTimeField era;

        Fields() {
        }

        /**
         * Copy the supported fields from a chronology into this container.
         * 
         * @param chrono  the chronology to copy from, not null
         */
        public void copyFieldsFrom(Chronology chrono) {
            DurationField durationField;
            if (isSupported(durationField = chrono.millis())) {
                millis = durationField;
            }
            if (isSupported(durationField = chrono.seconds())) {
                seconds = durationField;
            }
            if (isSupported(durationField = chrono.minutes())) {
                minutes = durationField;
            }
            if (isSupported(durationField = chrono.hours())) {
                hours = durationField;
            }
            if (isSupported(durationField = chrono.halfdays())) {
                halfdays = durationField;
            }
            if (isSupported(durationField = chrono.days())) {
                days = durationField;
            }
            if (isSupported(durationField = chrono.weeks())) {
                weeks = durationField;
            }
            if (isSupported(durationField = chrono.weekyears())) {
                weekyears = durationField;
            }
            if (isSupported(durationField = chrono.months())) {
                months = durationField;
            }
            if (isSupported(durationField = chrono.years())) {
                years = durationField;
            }
            if (isSupported(durationField = chrono.centuries())) {
                centuries = durationField;
            }
            if (isSupported(durationField = chrono.eras())) {
                eras = durationField;
            }

            DateTimeField dateTimeField;
            if (isSupported(dateTimeField = chrono.millisOfSecond())) {
                millisOfSecond = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.millisOfDay())) {
                millisOfDay = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.secondOfMinute())) {
                secondOfMinute = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.secondOfDay())) {
                secondOfDay = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.minuteOfHour())) {
                minuteOfHour = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.minuteOfDay())) {
                minuteOfDay = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.hourOfDay())) {
                hourOfDay = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.clockhourOfDay())) {
                clockhourOfDay = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.hourOfHalfday())) {
                hourOfHalfday = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.clockhourOfHalfday())) {
                clockhourOfHalfday = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.halfdayOfDay())) {
                halfdayOfDay = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.dayOfWeek())) {
                dayOfWeek = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.dayOfMonth())) {
                dayOfMonth = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.dayOfYear())) {
                dayOfYear = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.weekOfWeekyear())) {
                weekOfWeekyear = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.weekyear())) {
                weekyear = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.weekyearOfCentury())) {
                weekyearOfCentury = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.monthOfYear())) {
                monthOfYear = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.year())) {
                year = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.yearOfEra())) {
                yearOfEra = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.yearOfCentury())) {
                yearOfCentury = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.centuryOfEra())) {
                centuryOfEra = dateTimeField;
            }
            if (isSupported(dateTimeField = chrono.era())) {
                era = dateTimeField;
            }
        }

        private static boolean isSupported(DurationField field) {
            return field == null ? false : field.isSupported();
        }

        private static boolean isSupported(DateTimeField field) {
            return field == null ? false : field.isSupported();
        }
    }
}
