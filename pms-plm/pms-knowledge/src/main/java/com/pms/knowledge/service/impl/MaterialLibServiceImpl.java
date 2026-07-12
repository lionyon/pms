package com.pms.knowledge.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.knowledge.dto.MaterialDTO;
import com.pms.knowledge.entity.MaterialLib;
import com.pms.knowledge.mapper.MaterialLibMapper;
import com.pms.knowledge.service.MaterialLibService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class MaterialLibServiceImpl extends ServiceImpl<MaterialLibMapper, MaterialLib> implements MaterialLibService {

    @Override
    public void create(MaterialDTO dto) {
        MaterialLib material = new MaterialLib();
        BeanUtils.copyProperties(dto, material);
        save(material);
    }

    @Override
    public void update(MaterialDTO dto) {
        MaterialLib material = getById(dto.getId());
        if (material == null) return;
        BeanUtils.copyProperties(dto, material);
        updateById(material);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }
}
