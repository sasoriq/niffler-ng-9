package guru.qa.niffler.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import guru.qa.niffler.data.entity.userdata.UdUserEntity;

import java.util.UUID;

public record UserJson(
        @JsonProperty("id")
        UUID id,
        @JsonProperty("username")
        String username,
        @JsonProperty("firstname")
        String firstname,
        @JsonProperty("surname")
        String surname,
        @JsonProperty("fullname")
        String fullname,
        @JsonProperty("currency")
        CurrencyValues currency,
        @JsonProperty("photo")
        byte[] photo,
        @JsonProperty("photoSmall")
        byte[] photoSmall,
        @JsonProperty("friendshipStatus")
        FriendshipStatus friendshipStatus
) {
     public static UserJson fromEntity(UdUserEntity entity, FriendshipStatus friendshipStatus) {
         return new UserJson(
                 entity.getId(),
                 entity.getUsername(),
                 entity.getFirstname(),
                 entity.getSurname(),
                 entity.getFullName(),
                 entity.getCurrency(),
                 entity.getPhoto(),
                 entity.getPhotoSmall(),
                 friendshipStatus
         );
     }
}
