package cn.campus.kit.mapper;

import cn.campus.kit.dto.LoanQuery;
import cn.campus.kit.entity.Loan;
import cn.campus.kit.entity.LoanStatus;
import cn.campus.kit.vo.LoanVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 借用单和库存的原子写操作。修改库存与改变状态必须处于同一事务。 */
@Mapper
public interface LoanMapper {
    long count(@Param("owner") Long owner, @Param("q") LoanQuery query);

    List<LoanVO> search(@Param("owner") Long owner, @Param("q") LoanQuery query,
                        @Param("offset") long offset, @Param("limit") int limit);

    LoanVO detail(@Param("id") long id);
    Loan lockLoan(@Param("id") long id);
    Integer lockAvailable(@Param("id") long equipmentId);

    int insert(Loan loan);
    int edit(Loan loan);
    int deletePending(@Param("id") long id);

    int transition(@Param("id") long id, @Param("from") LoanStatus from,
                   @Param("to") LoanStatus to, @Param("remark") String remark);

    int takeStock(Loan loan);
    int restoreStock(Loan loan);
}
