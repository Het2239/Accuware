package com.example.Accuware.entity;

import jakarta.persistence.*;

import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "staff_firm")
public class StaffFirm {

    @EmbeddedId
    private StaffFirmId id;

    @ManyToOne
    @MapsId("staffId")
    @JoinColumn(name = "staff_id")
    private Staff staff;

    @ManyToOne
    @MapsId("firmId")
    @JoinColumn(name = "firm_id")
    private Firm firm;

    @Column(name = "position", nullable = false)
    private String position;

    @Column(name = "joined_date", nullable = false)
    private LocalDate joinedDate;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;
}