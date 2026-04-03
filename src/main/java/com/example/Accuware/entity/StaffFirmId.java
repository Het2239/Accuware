package com.example.Accuware.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class StaffFirmId implements Serializable {

    @Column(name = "staff_id")
    private Integer staffId;

    @Column(name = "firm_id")
    private Integer firmId;
}


