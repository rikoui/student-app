package com.pers.aiday01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pers.aiday01.entity.Student;
import com.pers.aiday01.vo.StudentRankVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生 Mapper
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {

    List<StudentRankVO> selectRanking(@Param("className") String className);
}
