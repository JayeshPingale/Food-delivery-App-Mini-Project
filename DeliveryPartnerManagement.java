package com.foodorder.admin;

import com.foodorder.common.data.DeliveryPartnerData;
import com.foodorder.common.models.DeliveryPartner;

import java.util.List;

public class DeliveryPartnerManagement {

    private final DeliveryPartnerData deliveryPartnerData;

    public DeliveryPartnerManagement(DeliveryPartnerData deliveryPartnerData) {
        if (deliveryPartnerData == null) {
            throw new IllegalArgumentException("DeliveryPartnerData instance cannot be null.");
        }
        this.deliveryPartnerData = deliveryPartnerData;
    }

  
    public void addDeliveryPartner(DeliveryPartner partner) {
        if (partner == null) {
            throw new IllegalArgumentException("Delivery partner cannot be null.");
        }

        // Check if name already exists to avoid duplicates (optional)
        List<DeliveryPartner> allPartners = deliveryPartnerData.getAllDeliveryPartners();
        boolean exists = allPartners.stream()
                .anyMatch(p -> p.getName().equalsIgnoreCase(partner.getName()));
        if (exists) {
            throw new IllegalArgumentException("Delivery partner with name '" + partner.getName() + "' already exists.");
        }

        deliveryPartnerData.addDeliveryPartner(partner);
        System.out.println("Delivery partner added successfully: " + partner.getName());
    }

    public void updateDeliveryPartner(DeliveryPartner partner) {
        if (partner == null) {
            throw new IllegalArgumentException("Delivery partner cannot be null.");
        }

        DeliveryPartner existing = deliveryPartnerData.getDeliveryPartnerById(partner.getPartnerId());
        if (existing == null) {
            System.out.println("Delivery partner with ID " + partner.getPartnerId() + " not found.");
            return;
        }

        if (!existing.getName().equalsIgnoreCase(partner.getName())) {
            List<DeliveryPartner> allPartners = deliveryPartnerData.getAllDeliveryPartners();
            boolean exists = allPartners.stream()
                    .anyMatch(p -> p.getName().equalsIgnoreCase(partner.getName()));
            if (exists) {
                throw new IllegalArgumentException("Delivery partner with name '" + partner.getName() + "' already exists.");
            }
        }

        deliveryPartnerData.updateDeliveryPartner(partner);
        System.out.println("Delivery partner updated successfully: " + partner.getName());
    }

 
    public void deleteDeliveryPartner(int partnerId) {
        DeliveryPartner existing = deliveryPartnerData.getDeliveryPartnerById(partnerId);
        if (existing == null) {
            System.out.println("Delivery partner with ID " + partnerId + " does not exist.");
            return;
        }
        deliveryPartnerData.deleteDeliveryPartner(partnerId);
        System.out.println("Delivery partner deleted successfully: " + existing.getName());
    }

    public List<DeliveryPartner> listAllDeliveryPartners() {
        return deliveryPartnerData.getAllDeliveryPartners();
    }
}
