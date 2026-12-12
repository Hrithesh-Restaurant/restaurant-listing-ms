package com.codeDecode.RestaurentListing.service;

import com.codeDecode.RestaurentListing.dto.RestaurantDTO;
import com.codeDecode.RestaurentListing.entity.Restaurant;
import com.codeDecode.RestaurentListing.mapper.RestaurantMapper;
import com.codeDecode.RestaurentListing.repo.RestaurantRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RestaurantService
{
    @Autowired
    private RestaurantRepo restaurantRepo;

    public List<RestaurantDTO> findAllRestaurants()
    {
       List<Restaurant> restaurants = restaurantRepo.findAll();

        List<RestaurantDTO> restaurantDTOList = restaurants.stream()
                .map(restaurant -> RestaurantMapper.Instance.mapRestauranttoRestaurantDTO(restaurant))
                .collect(Collectors.toList());
        return restaurantDTOList;
    }

    public RestaurantDTO addRestaurantInDB(RestaurantDTO restaurantDTO)
    {
        Restaurant savedRestaurant = restaurantRepo.save(RestaurantMapper.Instance.mapRestaurantDTOtoRestaurant(restaurantDTO));
        return RestaurantMapper.Instance.mapRestauranttoRestaurantDTO(savedRestaurant);
    }

    public ResponseEntity<RestaurantDTO> fetchRestaurantById(Integer id)
    {
        Optional<Restaurant> restaurant = restaurantRepo.findById(id);
        if(restaurant.isPresent())
        {
            return new ResponseEntity<>(RestaurantMapper.Instance.mapRestauranttoRestaurantDTO(restaurant.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>((HttpHeaders) null, HttpStatus.NOT_FOUND);
    }

}
