package com.martialartssystem.dto.progression;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewForm {

    private Long martialClassId;

    private Long privateSessionId;

    @NotNull(message = "Vui lòng chọn số sao đánh giá (1 đến 5).")
    @Min(value = 1, message = "Điểm đánh giá phải từ 1 đến 5 sao.")
    @Max(value = 5, message = "Điểm đánh giá phải từ 1 đến 5 sao.")
    private Integer rating = 5;

    @Size(max = 1000, message = "Nội dung đánh giá tối đa 1000 ký tự.")
    private String comment;

    public Long getMartialClassId() {
        return martialClassId;
    }

    public void setMartialClassId(Long martialClassId) {
        this.martialClassId = martialClassId;
    }

    public Long getPrivateSessionId() {
        return privateSessionId;
    }

    public void setPrivateSessionId(Long privateSessionId) {
        this.privateSessionId = privateSessionId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
