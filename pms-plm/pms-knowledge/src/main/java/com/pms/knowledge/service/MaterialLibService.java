package com.pms.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.knowledge.dto.MaterialDTO;
import com.pms.knowledge.entity.MaterialLib;

public interface MaterialLibService extends IService<MaterialLib> {
    void create(MaterialDTO dto);
    void update(MaterialDTO dto);
    void delete(Long id);
}
