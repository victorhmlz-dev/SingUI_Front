/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package singui_front.model;

import jakarta.json.bind.annotation.JsonbTransient;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 *
 * @author javi
 */

@XmlRootElement


public class DmmOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    @NotNull
    private Date date;
    @NotNull
    @Size(min = 1, max = 50)
    private String status;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @NotNull
    private BigDecimal total;
    @Size(max = 50)
    private String payMethod;
    
    private List<DmmProduct> dmmProductList;
    
    private ResUsers employeeId;
    
    private ResUsers customerId;
    
    private List<DmmTable> dmmTableList;

    public DmmOrder() {
    }

    public DmmOrder(Integer id) {
        this.id = id;
    }

    public DmmOrder(Integer id, Date date, String status, BigDecimal total) {
        this.id = id;
        this.date = date;
        this.status = status;
        this.total = total;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getPayMethod() {
        return payMethod;
    }

    public void setPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    @XmlTransient
    @JsonbTransient

    public List<DmmProduct> getDmmProductList() {
        return dmmProductList;
    }

    public void setDmmProductList(List<DmmProduct> dmmProductList) {
        this.dmmProductList = dmmProductList;
    }

    public ResUsers getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(ResUsers employeeId) {
        this.employeeId = employeeId;
    }

    public ResUsers getCustomerId() {
        return customerId;
    }

    public void setCustomerId(ResUsers customerId) {
        this.customerId = customerId;
    }

    @XmlTransient
    @JsonbTransient
    public List<DmmTable> getDmmTableList() {
        return dmmTableList;
    }

    public void setDmmTableList(List<DmmTable> dmmTableList) {
        this.dmmTableList = dmmTableList;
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
        if (!(object instanceof DmmOrder)) {
            return false;
        }
        DmmOrder other = (DmmOrder) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entities.DmmOrder[ id=" + id + " ]";
    }
    
}
