package com.iwish.models;

public class GiftChat {

    private final String groupId;
    private final int wishId;
    private final String giftName;
    private final String recipient;
    private final double collectedAmount;
    private final double price;

    public GiftChat(String groupId, int wishId,
            String giftName, String recipient,
            double collectedAmount, double price) {

        this.groupId = groupId;
        this.wishId = wishId;
        this.giftName = giftName;
        this.recipient = recipient;
        this.collectedAmount = collectedAmount;
        this.price = price;
    }

    public String getGroupId() {
        return groupId;
    }

    public int getWishId() {
        return wishId;
    }

    public String getGiftName() {
        return giftName;
    }

    public String getRecipient() {
        return recipient;
    }

    public double getCollectedAmount() {
        return collectedAmount;
    }

    public double getPrice() {
        return price;
    }
}
