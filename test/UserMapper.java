@Mapper
public interface UserMapper {

    // C：插入（返回自增主键）
    int insert(User user);

    // C：批量插入
    int insertBatch(@Param("list") List<User> list);

    // R：按主键id查询
    User selectById(@Param("id") Long id);

    // R：模糊查询
    List<User> selectByUsernameLike(@Param("keyword") String keyword);

    // R：IN 查询
    List<User> selectByIds(@Param("ids") List<Long> ids);

    // U：仅更新非空字段
    int updateById(User user);

    // U：指定字段：更新手机号
    int updatePhoneById(@Param("id") Long id,
                        @Param("phone") String phone);

    // D：单删
    int deleteById(@Param("id") Long id);

    // D：批量删除
    int deleteByIds(@Param("ids") List<Long> ids);

    // 动态条件查询
    List<User> selectByMulti(@Param("username") String username,
                             @Param("minAge") Integer minAge,
                             @Param("maxAge") Integer maxAge);

    // 批量更新手机号
    int batchUpdatePhone(@Param("list") List<User> list);

}