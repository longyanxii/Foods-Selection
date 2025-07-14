package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
    public Result queryByTypeList(List<ShopType> typeList) {
        String shopTypeJson = stringRedisTemplate.opsForValue().get(CACHE_SHOP_TYPE_KEY+typeList);
        if (StrUtil.isNotBlank(shopTypeJson)) {
            // 如果缓存存在，解析 JSON 为 List<ShopType>
            List<ShopType> cachedTypeList = JSONUtil.toList(shopTypeJson, ShopType.class);
            return Result.ok(cachedTypeList);
        }
        List<ShopType> dbTypeList = query().orderByAsc("sort").list();
        if (dbTypeList == null || dbTypeList.isEmpty()) {
            return Result.fail("店铺类型不存在！");
        }
        stringRedisTemplate.opsForList().rightPush(CACHE_SHOP_TYPE_KEY+typeList,JSONUtil.toJsonStr(dbTypeList));
        return Result.ok(dbTypeList);
    }
}
