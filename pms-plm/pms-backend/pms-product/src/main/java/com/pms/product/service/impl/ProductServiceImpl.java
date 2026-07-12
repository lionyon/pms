package com.pms.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.exception.BusinessException;
import com.pms.product.dto.ProductCreateDTO;
import com.pms.product.dto.ProductQueryDTO;
import com.pms.product.dto.ProductUpdateDTO;
import com.pms.product.entity.*;
import com.pms.product.mapper.*;
import com.pms.product.service.ProductService;
import com.pms.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductSampleMapper productSampleMapper;
    private final ProductMoldMapper productMoldMapper;
    private final ProductDocumentMapper productDocumentMapper;
    private final ProductCostMapper productCostMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", allEntries = true)
    public ProductVO create(ProductCreateDTO dto) {
        Product product = BeanUtil.copyProperties(dto, Product.class);
        product.setProductCode(generateCode());
        if (StrUtil.isBlank(product.getStatus())) {
            product.setStatus("DEVELOPING");
        }
        save(product);
        if (CollUtil.isNotEmpty(dto.getSampleIds())) {
            for (Long sampleId : dto.getSampleIds()) {
                linkSample(product.getId(), sampleId, null, null);
            }
        }
        if (CollUtil.isNotEmpty(dto.getMoldIds())) {
            for (Long moldId : dto.getMoldIds()) {
                linkMold(product.getId(), moldId, null, null);
            }
        }
        log.info("Created product: {}", product.getProductCode());
        return toVO(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", allEntries = true)
    public ProductVO update(ProductUpdateDTO dto) {
        Product product = getById(dto.getId());
        if (product == null) {
            throw new BusinessException("产品不存在");
        }
        BeanUtil.copyProperties(dto, product, "id", "productCode", "createTime", "createBy", "deleted");
        updateById(product);
        log.info("Updated product: {}", product.getProductCode());
        return toVO(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "product", allEntries = true)
    public void delete(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("产品不存在");
        }
        removeById(id);
        productSampleMapper.delete(new LambdaQueryWrapper<ProductSample>().eq(ProductSample::getProductId, id));
        productMoldMapper.delete(new LambdaQueryWrapper<ProductMold>().eq(ProductMold::getProductId, id));
        productDocumentMapper.delete(new LambdaQueryWrapper<ProductDocument>().eq(ProductDocument::getProductId, id));
        productCostMapper.delete(new LambdaQueryWrapper<ProductCost>().eq(ProductCost::getProductId, id));
        log.info("Deleted product: {}", id);
    }

    @Override
    @Cacheable(value = "product", key = "#id")
    public ProductVO getById(Long id) {
        Product product = super.getById(id);
        return product == null ? null : toVO(product);
    }

    @Override
    public List<ProductVO> list(ProductQueryDTO dto) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotBlank(dto.getProductCode()), Product::getProductCode, dto.getProductCode())
                .like(StrUtil.isNotBlank(dto.getProductName()), Product::getProductName, dto.getProductName())
                .eq(StrUtil.isNotBlank(dto.getProductType()), Product::getProductType, dto.getProductType())
                .eq(StrUtil.isNotBlank(dto.getCategory()), Product::getCategory, dto.getCategory())
                .eq(StrUtil.isNotBlank(dto.getBrand()), Product::getBrand, dto.getBrand())
                .eq(StrUtil.isNotBlank(dto.getStatus()), Product::getStatus, dto.getStatus())
                .ge(dto.getLaunchDateStart() != null, Product::getLaunchDate, dto.getLaunchDateStart())
                .le(dto.getLaunchDateEnd() != null, Product::getLaunchDate, dto.getLaunchDateEnd())
                .orderByDesc(Product::getCreateTime);
        Page<Product> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()), wrapper);
        return page.getRecords().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void linkSample(Long productId, Long sampleId, String sampleCode, String sampleName) {
        ProductSample ps = new ProductSample();
        ps.setProductId(productId);
        ps.setSampleId(sampleId);
        ps.setSampleCode(sampleCode);
        ps.setSampleName(sampleName);
        productSampleMapper.insert(ps);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlinkSample(Long productId, Long sampleId) {
        productSampleMapper.delete(new LambdaQueryWrapper<ProductSample>()
                .eq(ProductSample::getProductId, productId)
                .eq(ProductSample::getSampleId, sampleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void linkMold(Long productId, Long moldId, String moldCode, String moldName) {
        ProductMold pm = new ProductMold();
        pm.setProductId(productId);
        pm.setMoldId(moldId);
        pm.setMoldCode(moldCode);
        pm.setMoldName(moldName);
        productMoldMapper.insert(pm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlinkMold(Long productId, Long moldId) {
        productMoldMapper.delete(new LambdaQueryWrapper<ProductMold>()
                .eq(ProductMold::getProductId, productId)
                .eq(ProductMold::getMoldId, moldId));
    }

    private ProductVO toVO(Product product) {
        ProductVO vo = BeanUtil.copyProperties(product, ProductVO.class);
        List<ProductSample> samples = productSampleMapper.selectList(
                new LambdaQueryWrapper<ProductSample>().eq(ProductSample::getProductId, product.getId()));
        vo.setSamples(samples.stream().map(s -> {
            ProductVO.SampleRelation sr = new ProductVO.SampleRelation();
            sr.setId(s.getId());
            sr.setSampleId(s.getSampleId());
            sr.setSampleCode(s.getSampleCode());
            sr.setSampleName(s.getSampleName());
            sr.setQuantity(s.getQuantity());
            return sr;
        }).collect(Collectors.toList()));
        List<ProductMold> molds = productMoldMapper.selectList(
                new LambdaQueryWrapper<ProductMold>().eq(ProductMold::getProductId, product.getId()));
        vo.setMolds(molds.stream().map(m -> {
            ProductVO.MoldRelation mr = new ProductVO.MoldRelation();
            mr.setId(m.getId());
            mr.setMoldId(m.getMoldId());
            mr.setMoldCode(m.getMoldCode());
            mr.setMoldName(m.getMoldName());
            mr.setMoldType(m.getMoldType());
            mr.setStatus(m.getStatus());
            return mr;
        }).collect(Collectors.toList()));
        List<ProductCost> costs = productCostMapper.selectList(
                new LambdaQueryWrapper<ProductCost>().eq(ProductCost::getProductId, product.getId()));
        vo.setCosts(costs.stream().map(c -> {
            ProductVO.CostRelation cr = new ProductVO.CostRelation();
            cr.setId(c.getId());
            cr.setCostType(c.getCostType());
            cr.setCostName(c.getCostName());
            cr.setAmount(c.getAmount());
            cr.setCurrency(c.getCurrency());
            return cr;
        }).collect(Collectors.toList()));
        return vo;
    }

    private synchronized String generateCode() {
        return "PD" + DateUtil.format(LocalDateTime.now(), DatePattern.PURE_DATE_PATTERN) + String.format("%04d", (int) (Math.random() * 10000));
    }
}