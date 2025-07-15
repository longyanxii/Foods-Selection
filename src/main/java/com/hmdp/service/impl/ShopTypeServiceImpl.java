package com.hmdp.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.List;

import static com.hmdp.utils.RedisConstants.CACHE_SHOP_TYPE_KEY;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result queryByTypeList() {
        List<String> shopTypeList = stringRedisTemplate.opsForList().range(CACHE_SHOP_TYPE_KEY,0,-1);
        if (CollectionUtil.isNotEmpty(shopTypeList)) {
            // 如果缓存存在，解析 JSON 为 List<ShopType>
            List<ShopType> cachedTypeList = JSONUtil.toList(shopTypeList.get(0),ShopType.class);
            return Result.ok(cachedTypeList);
        }
        List<ShopType> dbTypeList = query().orderByAsc("sort").list();
        if (CollectionUtil.isEmpty(dbTypeList)) {
            return Result.fail("店铺类型不存在！");
        }
        String jsonStr = JSONUtil.toJsonStr(dbTypeList);
        stringRedisTemplate.opsForList().leftPushAll(CACHE_SHOP_TYPE_KEY,jsonStr);




        /*String shopType = stringRedisTemplate.opsForValue().get(CACHE_SHOP_TYPE_KEY);
        if (!StrUtil.isEmpty(shopType)){
            List<ShopType> types  = JSONUtil.toList(shopType,ShopType.class);
            return Result.ok(types);
         }
        List<ShopType> dbTypeList = query().orderByAsc("sort").list();
        if (CollectionUtil.isEmpty(dbTypeList)) {
            return Result.fail("店铺类型不存在！");
        }
        stringRedisTemplate.opsForValue().set(CACHE_SHOP_TYPE_KEY,JSONUtil.toJsonStr(dbTypeList));*/
        return Result.ok(dbTypeList);
    }
}
