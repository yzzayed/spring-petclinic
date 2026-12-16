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

	private static final int MAX_SEARCH_DAYS = 365;

	/**
	 * Returns up to {@code count} weekdays, starting from {@code from}, that have fewer
	 * than {@value #MAX_VISITS_PER_DAY} visits booked. The search examines at most
	 * {@value #MAX_SEARCH_DAYS} calendar days and may return fewer than {@code count} days
	 * if that search window has too few available weekdays. A count of zero returns an empty
	 * list; negative counts are rejected.
	 * @throws IllegalArgumentException if {@code count} is negative
	 */
	public List<LocalDate> nextAvailableDays(LocalDate from, int count, List<Visit> existing) {
		if (count < 0) {
			throw new IllegalArgumentException("count must not be negative");
		}

		List<LocalDate> result = new ArrayList<>();
		for (int daysScanned = 0; daysScanned < MAX_SEARCH_DAYS && result.size() < count; daysScanned++) {
			final LocalDate candidate = from.plusDays(daysScanned);
			boolean weekday = candidate.getDayOfWeek() != DayOfWeek.SATURDAY
					&& candidate.getDayOfWeek() != DayOfWeek.SUNDAY;
			long booked = existing.stream().filter(v -> candidate.equals(v.getDate())).count();
			if (weekday && booked < MAX_VISITS_PER_DAY) {
				result.add(candidate);
			}
		}
		return result;
	}

}
