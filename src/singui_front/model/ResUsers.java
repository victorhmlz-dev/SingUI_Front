/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package singui_front.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 *
 * @author javi
 */

@XmlRootElement
@XmlAccessorType(XmlAccessType.PROPERTY)
public class ResUsers implements Serializable {

    private static final long serialVersionUID = 1L;

    private final SimpleObjectProperty<Integer> id;
    @NotNull
    @Size(min = 1, max = 255)
    private final SimpleStringProperty name;
    @NotNull
    @Size(min = 1, max = 255)
    private final SimpleStringProperty lastname;
    // @Pattern(regexp="[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*@(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?", message="Invalid email")//if the field contains email address consider using this annotation to enforce field validation
    @Size(max = 255)
    private final SimpleStringProperty email;
    // @Pattern(regexp="^\\(?(\\d{3})\\)?[- ]?(\\d{3})[- ]?(\\d{4})$", message="Invalid phone/fax format, should be as xxx-xxx-xxxx")//if the field contains phone or fax number consider using this annotation to enforce field validation
    @Size(max = 50)
    private final SimpleStringProperty phone;
    @NotNull
    @Size(min = 1, max = 255)
    private final SimpleStringProperty login;
    @Size(max = 100)
    private final SimpleStringProperty rol;
    private final SimpleObjectProperty<Integer> visits;
    @Size(max = 50)
    private final SimpleStringProperty status;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    private final SimpleObjectProperty<BigDecimal> spent;
    private List<DmmOrder> dmmOrderList;
    private List<DmmOrder> dmmOrderList1;

    public ResUsers() {
        this.id = new SimpleObjectProperty<>();
        this.name = new SimpleStringProperty();
        this.lastname = new SimpleStringProperty();
        this.email = new SimpleStringProperty();
        this.phone = new SimpleStringProperty();
        this.login = new SimpleStringProperty();
        this.rol = new SimpleStringProperty();
        this.visits = new SimpleObjectProperty<>();
        this.status = new SimpleStringProperty();
        this.spent = new SimpleObjectProperty<>();
    }

    public ResUsers(Integer id) {
        this();
        this.id.set(id);
    }

    public ResUsers(Integer id, String name, String lastname, String login) {
        this();
        this.id.set(id);
        this.name.set(name);
        this.lastname.set(lastname);
        this.login.set(login);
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

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public String getLastname() {
        return lastname.get();
    }

    public void setLastname(String lastname) {
        this.lastname.set(lastname);
    }

    public SimpleStringProperty lastnameProperty() {
        return lastname;
    }

    public String getEmail() {
        return email.get();
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public SimpleStringProperty emailProperty() {
        return email;
    }

    public String getPhone() {
        return phone.get();
    }

    public void setPhone(String phone) {
        this.phone.set(phone);
    }

    public SimpleStringProperty phoneProperty() {
        return phone;
    }

    public String getLogin() {
        return login.get();
    }

    public void setLogin(String login) {
        this.login.set(login);
    }

    public SimpleStringProperty loginProperty() {
        return login;
    }

    public String getRol() {
        return rol.get();
    }

    public void setRol(String rol) {
        this.rol.set(rol);
    }

    public SimpleStringProperty rolProperty() {
        return rol;
    }

    public Integer getVisits() {
        return visits.get();
    }

    public void setVisits(Integer visits) {
        this.visits.set(visits);
    }

    public SimpleObjectProperty<Integer> visitsProperty() {
        return visits;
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

    public BigDecimal getSpent() {
        return spent.get();
    }

    public void setSpent(BigDecimal spent) {
        this.spent.set(spent);
    }

    public SimpleObjectProperty<BigDecimal> spentProperty() {
        return spent;
    }

    @XmlTransient
    @JsonbTransient
    public List<DmmOrder> getDmmOrderList() {
        return dmmOrderList;
    }

    public void setDmmOrderList(List<DmmOrder> dmmOrderList) {
        this.dmmOrderList = dmmOrderList;
    }

    @XmlTransient
    @JsonbTransient
    public List<DmmOrder> getDmmOrderList1() {
        return dmmOrderList1;
    }

    public void setDmmOrderList1(List<DmmOrder> dmmOrderList1) {
        this.dmmOrderList1 = dmmOrderList1;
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
        if (!(object instanceof ResUsers)) {
            return false;
        }
        ResUsers other = (ResUsers) object;
        Integer thisId = this.getId();
        Integer otherId = other.getId();
        if ((thisId == null && otherId != null) || (thisId != null && !thisId.equals(otherId))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entities.ResUsers[ id=" + getId() + " ]";
    }
    
}
