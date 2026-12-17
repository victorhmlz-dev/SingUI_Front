/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package singui_front.model;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.io.Serializable;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author javi
 */

@XmlRootElement
@XmlAccessorType(XmlAccessType.PROPERTY)
public class DmmTable implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private final SimpleObjectProperty<Integer> id;
  


    private final SimpleIntegerProperty number;
  
    private final SimpleIntegerProperty capacity;
    private final SimpleStringProperty location;
    private final SimpleStringProperty status;
    private final SimpleObjectProperty<DmmOrder> orderId;

    public DmmTable() {
        this.id = new SimpleObjectProperty<>();
        this.number = new SimpleIntegerProperty();
        this.capacity = new SimpleIntegerProperty();
        this.location = new SimpleStringProperty();
        this.status = new SimpleStringProperty();
        this.orderId = new SimpleObjectProperty<>();
    }

    public DmmTable(Integer id) {
        this();
        this.id.set(id);
    }

    public DmmTable(Integer id, int number, int capacity, String status) {
        this();
        this.id.set(id);
        this.number.set(number);
        this.capacity.set(capacity);
        this.status.set(status);
    }

    public Integer getId() {
        return id.get();
    }

    public void setId(Integer id) {
        this.id.set(id);
    }

    public SimpleObjectProperty<Integer> idProperty() {
        return id;
    }

    public int getNumber() {
        return number.get();
    }

    public void setNumber(int number) {
        this.number.set(number);
    }

    public SimpleIntegerProperty numberProperty() {
        return number;
    }

    public int getCapacity() {
        return capacity.get();
    }

    public void setCapacity(int capacity) {
        this.capacity.set(capacity);
    }

    public SimpleIntegerProperty capacityProperty() {
        return capacity;
    }

    public String getLocation() {
        return location.get();
    }

    public void setLocation(String location) {
        this.location.set(location);
    }

    public SimpleStringProperty locationProperty() {
        return location;
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String status) {
        this.status.set(status);
    }

    public SimpleStringProperty statusProperty() {
        return status;
    }

    public DmmOrder getOrderId() {
        return orderId.get();
    }

    public void setOrderId(DmmOrder orderId) {
        this.orderId.set(orderId);
    }

    public SimpleObjectProperty<DmmOrder> orderIdProperty() {
        return orderId;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (getId() != null ? getId().hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof DmmTable)) {
            return false;
        }
        DmmTable other = (DmmTable) object;
        Integer thisId = this.getId();
        Integer otherId = other.getId();
        if ((thisId == null && otherId != null) || (thisId != null && !thisId.equals(otherId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entities.DmmTable[ id=" + getId() + " ]";
    }
    
}
