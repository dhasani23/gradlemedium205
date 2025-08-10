package com.gradlemedium205.productcatalog.mapper;

import com.gradlemedium205.productcatalog.entity.Inventory;
import com.gradlemedium205.productcatalog.dto.InventoryDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper utility for converting between Inventory entity and InventoryDto.
 * This class provides methods to map between domain entities and DTOs to maintain
 * separation between the persistence layer and the presentation layer.
 */
public class InventoryMapper {

    /**
     * Converts an Inventory entity to an InventoryDto
     *
     * @param inventory The inventory entity to convert
     * @return A new InventoryDto populated with data from the entity
     */
    public static InventoryDto toDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        InventoryDto dto = new InventoryDto();
        dto.setId(inventory.getId());
        
        if (inventory.getProduct() != null) {
            dto.setProductId(inventory.getProduct().getId());
            dto.setProductName(inventory.getProduct().getName());
        }
        
        dto.setQuantity(inventory.getQuantity());
        dto.setReservedQuantity(inventory.getReservedQuantity());
        dto.setAvailableQuantity(inventory.getAvailableQuantity());
        dto.setReorderLevel(inventory.getReorderLevel());
        dto.setLocation(inventory.getLocation());
        dto.setLastUpdated(inventory.getLastUpdated() != null 
                ? inventory.getLastUpdated() 
                : LocalDateTime.now());
                
        return dto;
    }

    /**
     * Converts an InventoryDto to an Inventory entity
     *
     * @param inventoryDto The inventory DTO to convert
     * @return A new Inventory entity populated with data from the DTO
     */
    public static Inventory toEntity(InventoryDto inventoryDto) {
        if (inventoryDto == null) {
            return null;
        }

        Inventory entity = new Inventory();
        
        // Note: product relationship must be set externally since we only have the ID in the DTO
        // and need the actual Product entity reference
        
        entity.setId(inventoryDto.getId());
        entity.setQuantity(inventoryDto.getQuantity());
        entity.setReservedQuantity(inventoryDto.getReservedQuantity());
        entity.setReorderLevel(inventoryDto.getReorderLevel());
        entity.setLocation(inventoryDto.getLocation());
        entity.setLastUpdated(inventoryDto.getLastUpdated() != null 
                ? inventoryDto.getLastUpdated() 
                : LocalDateTime.now());
                
        return entity;
    }

    /**
     * Converts a list of Inventory entities to a list of InventoryDto objects
     *
     * @param inventories The list of inventory entities to convert
     * @return A list of InventoryDto objects
     */
    public static List<InventoryDto> toDtoList(List<Inventory> inventories) {
        if (inventories == null) {
            return new ArrayList<>();
        }
        
        return inventories.stream()
                .map(InventoryMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of InventoryDto objects to a list of Inventory entities
     *
     * @param inventoryDtos The list of inventory DTOs to convert
     * @return A list of Inventory entities
     */
    public static List<Inventory> toEntityList(List<InventoryDto> inventoryDtos) {
        if (inventoryDtos == null) {
            return new ArrayList<>();
        }
        
        return inventoryDtos.stream()
                .map(InventoryMapper::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing Inventory entity with data from an InventoryDto
     *
     * @param inventoryDto The source DTO with updated data
     * @param inventory The target entity to update
     */
    public static void updateEntity(InventoryDto inventoryDto, Inventory inventory) {
        if (inventoryDto == null || inventory == null) {
            return;
        }
        
        // Don't update the ID or product relationship as these are identity fields
        
        inventory.setQuantity(inventoryDto.getQuantity());
        inventory.setReservedQuantity(inventoryDto.getReservedQuantity());
        inventory.setReorderLevel(inventoryDto.getReorderLevel());
        inventory.setLocation(inventoryDto.getLocation());
        
        // Only update lastUpdated if explicitly set in the DTO, otherwise let the entity manage this
        if (inventoryDto.getLastUpdated() != null) {
            inventory.setLastUpdated(inventoryDto.getLastUpdated());
        } else {
            // FIXME: Consider if we should automatically update lastUpdated here
            inventory.setLastUpdated(LocalDateTime.now());
        }
    }
}