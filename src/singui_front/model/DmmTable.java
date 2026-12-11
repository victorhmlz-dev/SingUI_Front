/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package singui_front.model;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;

/**
 *
 * @author javi
 */

@XmlRootElement

public class DmmTable implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Integer id;
  
    @NotNull

    private int number;
  
    @NotNull
    private int capacity;
    @Size(max = 100)
    private String location;
    @NotNull
    @Size(min = 1, max = 50)
    private String status;
    private DmmOrder orderId;

    public DmmTable() {
    }

    public DmmTable(Integer id) {
        this.id = id;
    }

    public DmmTable(Integer id, int number, int capacity, String status) {
        this.id = id;
        this.number = number;
        this.capacity = capacity;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public DmmOrder getOrderId() {
        return orderId;
    }

    public void setOrderId(DmmOrder orderId) {
        this.orderId = orderId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof DmmTable)) {
            return false;
        }
        DmmTable other = (DmmTable) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entities.DmmTable[ id=" + id + " ]";
    }
    
}
