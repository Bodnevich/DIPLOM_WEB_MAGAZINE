package ru.skypro.homework.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CreateCommentRequest {
    @NotBlank
    private  String text;
}
