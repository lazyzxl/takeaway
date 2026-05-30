package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);
    @Insert("insert into employee (name,username,status,password,phone,sex,id_number,create_time,create_user,update_time,update_user)" +
            "values (#{name},#{username},#{status},#{password},#{phone},#{sex},#{idNumber},#{createTime},#{createUser},#{updateTime},#{updateUser})")
    void insert(Employee employee);

    Page<Employee> page(EmployeePageQueryDTO employeePageQueryDTO);

    @Update("update employee set status = #{status} where id = #{id}")
    void startOrStop(Integer stauts, Long id);


    void update(Employee employee);

    @Select("select * from employee where id=#{id}")
    Employee getById(Long id);
}
