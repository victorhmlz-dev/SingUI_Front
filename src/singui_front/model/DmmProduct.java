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
import java.util.List;

/**
 *
 * @author javi
 */

@XmlRootElement

public class DmmProduct implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Integer id;
    
    @NotNull
    @Size(min = 1, max = 255)
    
    private String name;
    @Size(max = 65535)
    private String description;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @NotNull
    private BigDecimal price;
    @Size(max = 100)
    private String category;
    @NotNull
    private boolean disponibility;
    private List<DmmOrder> dmmOrderList;

    public DmmProduct() {
    }

    public DmmProduct(Integer id) {
        this.id = id;
    }

    public DmmProduct(Integer id, String name, BigDecimal price, boolean disponibility) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.disponibility = disponibility;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean getDisponibility() {
        return disponibility;
    }

    public void setDisponibility(boolean disponibility) {
        this.disponibility = disponibility;
    }

    @XmlTransient
    @JsonbTransient
    public List<DmmOrder> getDmmOrderList() {
        return dmmOrderList;
    }

    public void setDmmOrderList(List<DmmOrder> dmmOrderList) {
        this.dmmOrderList = dmmOrderList;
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
        if (!(object instanceof DmmProduct)) {
            return false;
        }
        DmmProduct other = (DmmProduct) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Entities.DmmProduct[ id=" + id + " ]";
    }
    
}
