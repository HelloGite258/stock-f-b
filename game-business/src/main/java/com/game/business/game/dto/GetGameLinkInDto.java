package com.game.business.game.dto;

import lombok.Data;

/**
 * @author Yu
 * date 2023-10-14 23:53
 * Version 1.0
 * @ClassName GetGameLinkInDto
 * @Description TODO
 */
@Data
public class GetGameLinkInDto {
    Integer gameId;
    Integer gameBrand;
    String gameCode;

    String language;
}
