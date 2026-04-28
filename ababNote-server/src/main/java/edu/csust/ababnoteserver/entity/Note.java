package edu.csust.ababnoteserver.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Note implements Serializable {

    private Integer id;
    private Integer userId;
    private String note;

}
