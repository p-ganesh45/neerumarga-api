
package com.neerumarga.neerumarga_api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "system_control")
public class SystemControl {

    @Id
    private Long id;

    public SystemControl() {
    }

    public SystemControl(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
