package com.pms.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.knowledge.dto.StandardPartDTO;
import com.pms.knowledge.entity.StandardPart;

public interface StandardPartService extends IService<StandardPart> {
    void create(StandardPartDTO dto);
    void update(StandardPartDTO dto);
    void delete(Long id);
}
