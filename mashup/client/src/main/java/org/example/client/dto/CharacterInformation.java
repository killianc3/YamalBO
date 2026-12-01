package org.example.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CharacterInformation(
        String characterName,
        String imgUrl,
        String actorName,
        String birthday,
        String deathday,
        String placeOfBirth) {
}
