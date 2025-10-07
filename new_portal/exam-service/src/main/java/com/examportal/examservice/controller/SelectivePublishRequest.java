package com.examportal.examservice.controller;

import lombok.Data;
import java.util.List;

@Data
public class SelectivePublishRequest {
    private List<Long> studentIds;
}