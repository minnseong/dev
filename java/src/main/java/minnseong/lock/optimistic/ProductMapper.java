package minnseong.lock.optimistic;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper {

    Product findById(Long id);

    int updateWithVersion(Product product);
}
