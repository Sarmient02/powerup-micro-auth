package co.com.sarmiento.api.mapper;

import co.com.sarmiento.api.dto.CreateUserDTO;
import co.com.sarmiento.api.dto.UserDTO;
import co.com.sarmiento.model.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserDTOMapper {

    UserDTO toResponse(User user);

    User toModel(CreateUserDTO userDTO);

}
