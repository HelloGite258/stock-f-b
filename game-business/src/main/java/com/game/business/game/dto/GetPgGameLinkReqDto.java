package com.game.business.game.dto;

import lombok.Data;

/**
 * @author Yu
 * date 2023-10-15 00:00
 * Version 1.0
 * @ClassName GetPgGameLinkReqDto
 * @Description TODO
 */
@Data
public class GetPgGameLinkReqDto {
    private Long playerId;
    private Long aid;
    private String gameCode;
    private String language;
}
