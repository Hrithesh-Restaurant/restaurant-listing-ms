package com.codeDecode.RestaurentListing.mapper;


import com.codeDecode.RestaurentListing.dto.RestaurantDTO;
import com.codeDecode.RestaurentListing.entity.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface RestaurantMapper
{
    RestaurantMapper Instance = Mappers.getMapper(RestaurantMapper.class);

    Restaurant mapRestaurantDTOtoRestaurant(RestaurantDTO restaurantDTO);


    RestaurantDTO mapRestauranttoRestaurantDTO(Restaurant restaurant);
}
