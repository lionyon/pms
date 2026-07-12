package com.pms.knowledge.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.knowledge.dto.StandardPartDTO;
import com.pms.knowledge.entity.StandardPart;
import com.pms.knowledge.mapper.StandardPartMapper;
import com.pms.knowledge.service.StandardPartService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class StandardPartServiceImpl extends ServiceImpl<StandardPartMapper, StandardPart> implements StandardPartService {

    @Override
    public void create(StandardPartDTO dto) {
        StandardPart part = new StandardPart();
        BeanUtils.copyProperties(dto, part);
        save(part);
    }

    @Override
    public void update(StandardPartDTO dto) {
        StandardPart part = getById(dto.getId());
        if (part == null) return;
        BeanUtils.copyProperties(dto, part);
        updateById(part);
    }

    @Override
    public void delete(Long id) {
        removeById(id);
    }
}
