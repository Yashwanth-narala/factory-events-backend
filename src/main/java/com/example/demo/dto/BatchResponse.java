package com.example.demo.dto;
import lombok.*;
import java.util.*;

@Getter
@Setter
@Builder
public class BatchResponse {

    private int accepted;
    private int deduped;
    private int updated;
    private int rejected;

    private List<Rejection> rejections;

    @Getter @Setter
    @AllArgsConstructor
    public static class Rejection {
        private String eventId;
        private String reason;
    }
}
