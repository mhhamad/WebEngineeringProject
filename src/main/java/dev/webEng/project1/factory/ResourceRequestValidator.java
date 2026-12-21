package dev.webEng.project1.factory;

import dev.webEng.project1.DTO.ResourceRequest;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ResourceRequestValidator
        implements ConstraintValidator<ValidResourceRequest, ResourceRequest> {

    @Override
    public boolean isValid(
            ResourceRequest req,
            ConstraintValidatorContext context) {

        if (req == null || req.getType() == null) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        
        if ((req.getOpenTime() == null) != (req.getCloseTime() == null)) {
            return require(context, false, "openTime");
        }

        if (req.getOpenTime() != null &&
                !req.getCloseTime().isAfter(req.getOpenTime())) {

            return require(context, false, "closeTime");
        }
        switch (req.getType()) {

            case LABORATORY:
                return require(context,
                        req.getLabNumber() != null && !req.getLabNumber().isBlank(),
                        "labNumber")
                        && require(context,
                                req.getSupervisor() != null && !req.getSupervisor().isBlank(),
                                "supervisor")
                        && require(context,
                                req.getAvailableWorkstations() != null
                                        && req.getAvailableWorkstations() >= 0,
                                "availableWorkstations");

            case WORKSTATION:
                return require(context,
                        req.getSpecifications() != null && !req.getSpecifications().isBlank(),
                        "specifications")
                        && require(context,
                                req.getOperatingSystem() != null && !req.getOperatingSystem().isBlank(),
                                "operatingSystem");

            case EQUIPMENT:
                return require(context,
                        req.getModel() != null && !req.getModel().isBlank(),
                        "model")
                        && require(context,
                                req.getSerialNumber() != null && !req.getSerialNumber().isBlank(),
                                "serialNumber");

            case MEETING_ROOM:
                return require(context,
                        req.getRoomNumber() != null && !req.getRoomNumber().isBlank(),
                        "roomNumber")
                        && require(context,
                                req.getSeatingCapacity() != null && req.getSeatingCapacity() > 0,
                                "seatingCapacity");

            default:
                return true;
        }
    }

    private boolean require(
            ConstraintValidatorContext context,
            boolean valid,
            String field) {

        if (!valid) {
            context.buildConstraintViolationWithTemplate(
                    field + " is required or invalid for this resource type")
                    .addPropertyNode(field)
                    .addConstraintViolation();
        }

        return valid;
    }
}