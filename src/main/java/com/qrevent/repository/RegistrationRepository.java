package com.qrevent.repository;

import com.qrevent.model.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    Optional<Registration> findByQrToken(String qrToken);

    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);

    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    Page<Registration> findByEventId(Long eventId, Pageable pageable);

    List<Registration> findByUserId(Long userId);

    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId AND r.checkedInAt IS NOT NULL")
    List<Registration> findCheckedInByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.status = 'CONFIRMED'")
    long countConfirmedByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.checkedInAt IS NOT NULL")
    long countCheckedInByEventId(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId AND " +
           "(LOWER(r.user.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.user.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Registration> searchByEventAndKeyword(@Param("eventId") Long eventId,
                                                @Param("keyword") String keyword,
                                                Pageable pageable);
}
