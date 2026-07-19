package com.cashew.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.cashew.user.User;
import com.cashew.user.UserDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusHistoryServiceTest {

  @Mock private StatusHistoryRepository repository;

  @Mock private UserDao userDao;

  @InjectMocks private StatusHistoryService service;

  @Test
  void recordTransition_recordsNotesOnlyChange() {
    lenient().when(userDao.getReference(1L)).thenReturn(new User());

    service.recordTransition(
        1L, HistoryEntityType.CUSTOMER_ORDER, 5L, "ORDERED", "old note", "ORDERED", "new note");

    ArgumentCaptor<StatusHistory> captor = ArgumentCaptor.forClass(StatusHistory.class);
    verify(repository).save(captor.capture());
    StatusHistory saved = captor.getValue();
    assertThat(saved.getFromStatus()).isEqualTo("ORDERED");
    assertThat(saved.getToStatus()).isEqualTo("ORDERED");
    assertThat(saved.getNote()).isEqualTo("new note");
  }

  @Test
  void recordTransition_noOpWhenNothingChanged() {
    service.recordTransition(
        1L, HistoryEntityType.CUSTOMER_ORDER, 5L, "ORDERED", "same", "ORDERED", "same");

    verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void recordTransition_statusOnlyChangeCarriesRetainedNote() {
    lenient().when(userDao.getReference(1L)).thenReturn(new User());

    service.recordTransition(
        1L, HistoryEntityType.PURCHASE_BATCH, 7L, "ORDERED", "retained", "RECEIVED", "retained");

    ArgumentCaptor<StatusHistory> captor = ArgumentCaptor.forClass(StatusHistory.class);
    verify(repository).save(captor.capture());
    StatusHistory saved = captor.getValue();
    assertThat(saved.getFromStatus()).isEqualTo("ORDERED");
    assertThat(saved.getToStatus()).isEqualTo("RECEIVED");
    assertThat(saved.getNote()).isEqualTo("retained");
  }

  @Test
  void record_persistsInitialTransitionUsingReference() {
    lenient().when(userDao.getReference(1L)).thenReturn(new User());

    service.record(1L, HistoryEntityType.CUSTOMER_ORDER, 5L, null, "ORDERED", "created");

    verify(repository).save(org.mockito.ArgumentMatchers.any(StatusHistory.class));
  }

  @Test
  void record_noOpWhenToStatusNull() {
    service.record(1L, HistoryEntityType.CUSTOMER_ORDER, 5L, null, null, null);

    verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
  }
}
