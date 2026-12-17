
package com.repairwarranty.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Diagnosis {

    private int diagnosisId;
    private int repairId;
    private int employeeId;
    private String problemFound;
    private String recommendedSolution;
    private String partsRequired;
    private BigDecimal estimatedCost;
    private LocalDateTime diagnosedAt;

    public Diagnosis() {
    }

    public Diagnosis(int repairId, int employeeId,
                     String problemFound, String recommendedSolution,
                     String partsRequired, BigDecimal estimatedCost) {
        this.repairId = repairId;
        this.employeeId = employeeId;
        this.problemFound = problemFound;
        this.recommendedSolution = recommendedSolution;
        this.partsRequired = partsRequired;
        this.estimatedCost = estimatedCost;
    }

    public int getDiagnosisId() {
        return diagnosisId;
    }

    public void setDiagnosisId(int diagnosisId) {
        this.diagnosisId = diagnosisId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getProblemFound() {
        return problemFound;
    }

    public void setProblemFound(String problemFound) {
        this.problemFound = problemFound;
    }

    public String getRecommendedSolution() {
        return recommendedSolution;
    }

    public void setRecommendedSolution(String recommendedSolution) {
        this.recommendedSolution = recommendedSolution;
    }

    public String getPartsRequired() {
        return partsRequired;
    }

    public void setPartsRequired(String partsRequired) {
        this.partsRequired = partsRequired;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public LocalDateTime getDiagnosedAt() {
        return diagnosedAt;
    }

    public void setDiagnosedAt(LocalDateTime diagnosedAt) {
        this.diagnosedAt = diagnosedAt;
    }
}
