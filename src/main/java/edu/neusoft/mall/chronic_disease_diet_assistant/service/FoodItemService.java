package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.FoodItemMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.FoodItem;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class FoodItemService {

    private final FoodItemMapper foodItemMapper;

    public FoodItemService(FoodItemMapper foodItemMapper) {
        this.foodItemMapper = foodItemMapper;
    }

    public PageResult<FoodItem> search(String keyword, int page, int size) {
        return search(keyword, "", "", page, size);
    }

    public PageResult<FoodItem> search(String keyword, String category, String suitableDisease, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 5), 30);
        int offset = (safePage - 1) * safeSize;
        return new PageResult<>(foodItemMapper.search(keyword, category, suitableDisease, offset, safeSize),
                safePage, safeSize, foodItemMapper.count(keyword, category, suitableDisease));
    }

    public List<String> findAllCategories() {
        return foodItemMapper.findAllCategories();
    }

    public long countAll() {
        return foodItemMapper.count("", "", "");
    }

    public FoodItem find(Long id) {
        FoodItem foodItem = foodItemMapper.findById(id);
        if (foodItem == null) {
            throw new IllegalArgumentException("食物不存在");
        }
        return foodItem;
    }

    public void save(FoodItem foodItem) {
        if (!StringUtils.hasText(foodItem.getName())) {
            throw new IllegalArgumentException("食物名称不能为空");
        }
        if (foodItem.getId() == null) {
            foodItemMapper.insert(foodItem);
        } else {
            foodItemMapper.update(foodItem);
        }
    }

    public void delete(Long id) {
        foodItemMapper.delete(id);
    }
}
