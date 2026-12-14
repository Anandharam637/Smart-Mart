package com.smartsupermarket.dto;

import java.util.List;

public class ArrangementUpdateRequest {
    private String arrangementName;
    private String status; // ACTIVE, DRAFT, ARCHIVED
    private List<SlotAssignmentUpdate> assignments;

    public static class SlotAssignmentUpdate {
        private Long productId;
        private Long slotId;

        public SlotAssignmentUpdate() {}

        public SlotAssignmentUpdate(Long productId, Long slotId) {
            this.productId = productId;
            this.slotId = slotId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Long getSlotId() {
            return slotId;
        }

        public void setSlotId(Long slotId) {
            this.slotId = slotId;
        }
    }

    public ArrangementUpdateRequest() {}

    public String getArrangementName() {
        return arrangementName;
    }

    public void setArrangementName(String arrangementName) {
        this.arrangementName = arrangementName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<SlotAssignmentUpdate> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<SlotAssignmentUpdate> assignments) {
        this.assignments = assignments;
    }
}
