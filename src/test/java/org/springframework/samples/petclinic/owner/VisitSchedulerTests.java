/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VisitSchedulerTests {

	private final VisitScheduler scheduler = new VisitScheduler();

	@Test
	void returnsExactlyTheRequestedWeekdaysAndSkipsWeekends() {
		LocalDate friday = LocalDate.of(2024, 6, 7);

		List<LocalDate> result = this.scheduler.nextAvailableDays(friday, 3, List.of());

		assertEquals(List.of(friday, friday.plusDays(3), friday.plusDays(4)), result);
	}

	@Test
	void countsVisitsByDateValueAndPreservesDailyCapacity() {
		LocalDate monday = LocalDate.of(2024, 6, 3);
		LocalDate equalButDistinctDate = LocalDate.parse(monday.toString());
		assertNotSame(monday, equalButDistinctDate);

		assertEquals(List.of(monday.plusDays(1)), this.scheduler.nextAvailableDays(monday, 1,
				visitsOn(equalButDistinctDate, 8)));
		assertEquals(List.of(monday), this.scheduler.nextAvailableDays(monday, 1, visitsOn(equalButDistinctDate, 7)));
	}

	@Test
	void zeroCountReturnsEmptyList() {
		assertEquals(List.of(), this.scheduler.nextAvailableDays(LocalDate.of(2024, 6, 3), 0, List.of()));
	}

	@Test
	void negativeCountIsRejected() {
		assertThrows(IllegalArgumentException.class,
				() -> this.scheduler.nextAvailableDays(LocalDate.of(2024, 6, 3), -1, List.of()));
	}

	@Test
	void returnsAvailableDaysFoundWithinBoundedSearchWindow() {
		LocalDate from = LocalDate.of(2024, 6, 3);
		List<Visit> existing = new ArrayList<>();
		for (int dayOffset = 0; dayOffset < 365; dayOffset++) {
			LocalDate day = from.plusDays(dayOffset);
			if (day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY) {
				existing.addAll(visitsOn(day, 8));
			}
		}

		assertEquals(List.of(), this.scheduler.nextAvailableDays(from, 1, existing));
	}

	private static List<Visit> visitsOn(LocalDate date, int count) {
		List<Visit> visits = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			Visit visit = new Visit();
			visit.setDate(date);
			visits.add(visit);
		}
		return visits;
	}

}
