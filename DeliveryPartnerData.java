package com.foodorder.common.data;

import com.foodorder.common.models.DeliveryPartner;

import java.util.List;

public interface DeliveryPartnerData {

	void addDeliveryPartner(DeliveryPartner partner);

	void updateDeliveryPartner(DeliveryPartner partner);

	void deleteDeliveryPartner(int partnerId);

	DeliveryPartner getDeliveryPartnerById(int partnerId);

	List<DeliveryPartner> getAllDeliveryPartners();
}
