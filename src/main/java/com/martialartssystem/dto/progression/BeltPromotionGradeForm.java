package com.martialartssystem.dto.progression;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class BeltPromotionGradeForm {

    @NotNull(message = "Vui lòng nhập điểm kỹ thuật (0.00 - 10.00).")
    @DecimalMin(value = "0.00", message = "Điểm kỹ thuật không được nhỏ hơn 0.")
    @DecimalMax(value = "10.00", message = "Điểm kỹ thuật không được vượt quá 10.")
    private BigDecimal techniqueScore;

    @NotNull(message = "Vui lòng nhập điểm đối kháng / thực hành (0.00 - 10.00).")
    @DecimalMin(value = "0.00", message = "Điểm đối kháng không được nhỏ hơn 0.")
    @DecimalMax(value = "10.00", message = "Điểm đối kháng không được vượt quá 10.")
    private BigDecimal sparringScore;

    @NotNull(message = "Vui lòng nhập điểm lý thuyết / võ đạo (0.00 - 10.00).")
    @DecimalMin(value = "0.00", message = "Điểm lý thuyết không được nhỏ hơn 0.")
    @DecimalMax(value = "10.00", message = "Điểm lý thuyết không được vượt quá 10.")
    private BigDecimal theoryScore;

    @Size(max = 1000, message = "Nhận xét giám khảo tối đa 1000 ký tự.")
    private String examinerComment;

    public BigDecimal getTechniqueScore() {
        return techniqueScore;
    }

    public void setTechniqueScore(BigDecimal techniqueScore) {
        this.techniqueScore = techniqueScore;
    }

    public BigDecimal getSparringScore() {
        return sparringScore;
    }

    public void setSparringScore(BigDecimal sparringScore) {
        this.sparringScore = sparringScore;
    }

    public BigDecimal getTheoryScore() {
        return theoryScore;
    }

    public void setTheoryScore(BigDecimal theoryScore) {
        this.theoryScore = theoryScore;
    }

    public String getExaminerComment() {
        return examinerComment;
    }

    public void setExaminerComment(String examinerComment) {
        this.examinerComment = examinerComment;
    }
}
