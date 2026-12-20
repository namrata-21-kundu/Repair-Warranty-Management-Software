
package com.repairwarranty.service;

import com.repairwarranty.exception.BusinessRuleException;
import com.repairwarranty.model.RepairRequest;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class RepairWorkflowService {

    private static final Map<RepairRequest.Status,
            Set<RepairRequest.Status>> ALLOWED_TRANSITIONS =
            new EnumMap<>(RepairRequest.Status.class);

    static {
        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.REQUESTED,
            EnumSet.of(
                RepairRequest.Status.UNDER_INSPECTION,
                RepairRequest.Status.CANCELLED
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.UNDER_INSPECTION,
            EnumSet.of(
                RepairRequest.Status.DIAGNOSED,
                RepairRequest.Status.CANCELLED
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.DIAGNOSED,
            EnumSet.of(
                RepairRequest.Status.AWAITING_APPROVAL
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.AWAITING_APPROVAL,
            EnumSet.of(
                RepairRequest.Status.APPROVED,
                RepairRequest.Status.REJECTED
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.APPROVED,
            EnumSet.of(
                RepairRequest.Status.UNDER_REPAIR
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.REJECTED,
            EnumSet.of(
                RepairRequest.Status.CLOSED
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.UNDER_REPAIR,
            EnumSet.of(
                RepairRequest.Status.COMPLETED
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.COMPLETED,
            EnumSet.of(
                RepairRequest.Status.READY_FOR_PICKUP
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.READY_FOR_PICKUP,
            EnumSet.of(
                RepairRequest.Status.CLOSED
            )
        );

        ALLOWED_TRANSITIONS.put(
            RepairRequest.Status.CANCELLED,
            EnumSet.of(
                RepairRequest.Status.CLOSED
            )
        );
    }

    public boolean isTransitionAllowed(
            RepairRequest.Status currentStatus,
            RepairRequest.Status newStatus) {

        if (currentStatus == null || newStatus == null) {
            return false;
        }

        Set<RepairRequest.Status> allowedStatuses =
                ALLOWED_TRANSITIONS.get(currentStatus);

        return allowedStatuses != null &&
                allowedStatuses.contains(newStatus);
    }

    public void validateTransition(
            RepairRequest.Status currentStatus,
            RepairRequest.Status newStatus) {

        if (!isTransitionAllowed(currentStatus, newStatus)) {
            throw new BusinessRuleException(
                "Invalid repair status transition: "
                + currentStatus + " -> " + newStatus
            );
        }
    }
}

