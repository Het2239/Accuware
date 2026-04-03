package com.example.Accuware.repository;

import com.example.Accuware.entity.StaffFirm;
import com.example.Accuware.entity.StaffFirmId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// StaffFirmRepository.java
@Repository
public interface StaffFirmRepository extends JpaRepository<StaffFirm, StaffFirmId> {

    @Query("SELECT sf FROM StaffFirm sf WHERE sf.id.staffId = :staffId")
    List<StaffFirm> findByStaffId(@Param("staffId") Integer staffId);

    @Query("SELECT sf FROM StaffFirm sf WHERE sf.id.firmId = :firmId")
    List<StaffFirm> findByFirmId(@Param("firmId") Integer firmId);

    @Query("SELECT sf FROM StaffFirm sf WHERE sf.id.firmId = :firmId AND sf.active = :active")
    List<StaffFirm> findByFirmIdAndActive(
            @Param("firmId") Integer firmId,
            @Param("active") Boolean active
    );

    @Query("SELECT sf FROM StaffFirm sf WHERE sf.id.staffId = :staffId AND sf.id.firmId = :firmId")
    Optional<StaffFirm> findByStaffIdAndFirmId(
            @Param("staffId") Integer staffId,
            @Param("firmId") Integer firmId
    );
}