package com.sidbi.onlinepan.security.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"temp_id", "msg", "mobile"})
@AllArgsConstructor
@NoArgsConstructor
@Hidden

public class SMSReq   {


    @JsonProperty("msg")
    private String message;

    @JsonProperty("mobile")
    private String mobile;
}
