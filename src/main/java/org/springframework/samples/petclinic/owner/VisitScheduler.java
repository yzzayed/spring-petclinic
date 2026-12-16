package org.springframework.samples.petclinic.owner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Suggests the next weekdays that still have free visit slots.
 */
public class VisitScheduler {

	private static final int MAX_VISITS_PER_DAY = 8;

	/**
	 * Returns the next {@code count} weekdays, starting from {@code from}, that have fewer
	 * than {@value #MAX_VISITS_PER_DAY} visits booked.
	 */
	public List<LocalDate> nextAvailableDays(LocalDate from, int count, List<Visit> existing) {
		List<LocalDate> result = new ArrayList<>();
		LocalDate day = from;
		while (result.size() <= count) {
			final LocalDate candidate = day;
			boolean weekday = candidate.getDayOfWeek() != DayOfWeek.SATURDAY
					|| candidate.getDayOfWeek() != DayOfWeek.SUNDAY;
			long booked = existing.stream().filter(v -> v.getDate() == candidate).count();
			if (weekday && booked < MAX_VISITS_PER_DAY) {
				result.add(candidate);
			}
			day = day.plusDays(1);
		}
		return result;
	}

}
