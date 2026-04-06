package com.adopt.revenuemanagement.mastermanagement.ServiceArea.model;


import com.adopt.revenuemanagement.core.dto.common.IBaseDto;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ServiceAreaPincodeRelDTO implements IBaseDto {

    private Long id;
    private Long serviceAreaId;
    private Long pincodeId;
    private Integer mvnoId;

    @Override
    public Long getIdentityKey() {return id;}

    @Override
    public Integer getMvnoId() { return mvnoId; }

    @Override
    public void setMvnoId(Integer mvnoId) { this.mvnoId = mvnoId;  }

    @Override
    public Long getBuId() {
        return null;
    }
}
