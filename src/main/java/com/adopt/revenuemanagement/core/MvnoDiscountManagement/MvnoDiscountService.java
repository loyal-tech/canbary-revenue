package com.adopt.revenuemanagement.core.MvnoDiscountManagement;

import com.adopt.revenuemanagement.rabbitmq.messages.MvnoDiscountMessage;

import java.util.List;

public interface MvnoDiscountService {

    MvnoDiscountDTO saveMvnoDiscount(MvnoDiscountDTO mvnoDiscountDTO);
    void saveMvnoDiscountFromMessageReceiver(MvnoDiscountMessage mvnoDiscountMessage);

    MvnoDiscountDTO updateMvnoDiscount(MvnoDiscountDTO mvnoDiscountDTO);

    boolean deleteAllMvnoDiscountByMvnoId(Long mvnoId);
}
