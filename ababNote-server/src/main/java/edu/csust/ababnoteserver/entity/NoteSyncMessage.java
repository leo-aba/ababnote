package edu.csust.ababnoteserver.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteSyncMessage {
    private String type;
    private Integer userId;
    private String note;
}
