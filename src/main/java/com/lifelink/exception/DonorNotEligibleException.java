package com.lifelink.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Thrown when the preliminary eligibility questionnaire or age/interval rules fail. */
public class DonorNotEligibleException extends LifeLinkException {
    private final List<String> reasons;

    public DonorNotEligibleException(List<String> reasons) {
        super("Preliminary screening indicates you should not donate right now:\n - "
                + String.join("\n - ", reasons)
                + "\n\nFinal eligibility is always determined by qualified medical professionals.");
        this.reasons = new ArrayList<>(reasons);
    }

    public DonorNotEligibleException(String reason) {
        this(Collections.singletonList(reason));
    }

    public List<String> getReasons() {
        return Collections.unmodifiableList(reasons);
    }
}
