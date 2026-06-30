package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.dto.ClassCreateParams;
import org.example.ivynotes.entity.ClassInfo;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.entity.UserClass;
import org.example.ivynotes.mapper.ClassInfoMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.mapper.UserClassMapper;
import org.example.ivynotes.security.SecurityUtils;
import org.example.ivynotes.service.ClassService;
import org.example.ivynotes.vo.ClassVO;
import org.example.ivynotes.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 班级服务实现
 */
@Slf4j
@Service
public class ClassServiceImpl implements ClassService {

    private final ClassInfoMapper classInfoMapper;
    private final UserClassMapper userClassMapper;
    private final SysUserMapper sysUserMapper;

    public ClassServiceImpl(ClassInfoMapper classInfoMapper, UserClassMapper userClassMapper,
                            SysUserMapper sysUserMapper) {
        this.classInfoMapper = classInfoMapper;
        this.userClassMapper = userClassMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public List<ClassVO> listMyClasses() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<UserClass> ucs = userClassMapper.selectList(
                new LambdaQueryWrapper<UserClass>().eq(UserClass::getUserId, userId));
        List<ClassVO> vos = new ArrayList<>();
        for (UserClass uc : ucs) {
            ClassInfo cls = classInfoMapper.selectById(uc.getClassId());
            if (cls != null && cls.getStatus() == 1) {
                vos.add(toVO(cls, false));
            }
        }
        return vos;
    }

    @Override
    public ClassVO getClassById(Long id) {
        ClassInfo cls = classInfoMapper.selectById(id);
        if (cls == null || cls.getStatus() == 0) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        return toVO(cls, true);
    }

    @Override
    @Transactional
    public ClassVO createClass(ClassCreateParams params) {
        Long teacherId = SecurityUtils.getCurrentUserId();
        ClassInfo cls = new ClassInfo();
        cls.setName(params.getName());
        cls.setGrade(params.getGrade());
        cls.setMajor(params.getMajor());
        cls.setTeacherId(teacherId);
        cls.setInviteCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        cls.setStudentCount(0);
        cls.setDescription(params.getDescription() != null ? params.getDescription() : "");
        cls.setStatus(1);
        classInfoMapper.insert(cls);
        log.info("班级创建成功: id={}, name={}", cls.getId(), cls.getName());
        return toVO(cls, false);
    }

    @Override
    @Transactional
    public void joinClass(String inviteCode) {
        Long userId = SecurityUtils.getCurrentUserId();
        ClassInfo cls = classInfoMapper.selectOne(
                new LambdaQueryWrapper<ClassInfo>().eq(ClassInfo::getInviteCode, inviteCode));
        if (cls == null || cls.getStatus() == 0) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        Long exists = userClassMapper.selectCount(
                new LambdaQueryWrapper<UserClass>()
                        .eq(UserClass::getUserId, userId)
                        .eq(UserClass::getClassId, cls.getId()));
        if (exists > 0) {
            throw new BusinessException(400, "已经加入该班级");
        }
        UserClass uc = new UserClass();
        uc.setUserId(userId);
        uc.setClassId(cls.getId());
        userClassMapper.insert(uc);
        classInfoMapper.incrStudentCount(cls.getId());
        log.info("用户 {} 加入班级 {}", userId, cls.getName());
    }

    @Override
    public List<ClassVO> listClassesByTeacher() {
        Long teacherId = SecurityUtils.getCurrentUserId();
        List<ClassInfo> classes = classInfoMapper.selectList(
                new LambdaQueryWrapper<ClassInfo>()
                        .eq(ClassInfo::getTeacherId, teacherId)
                        .eq(ClassInfo::getStatus, 1));
        List<ClassVO> vos = new ArrayList<>();
        for (ClassInfo cls : classes) {
            vos.add(toVO(cls, true));
        }
        return vos;
    }

    private ClassVO toVO(ClassInfo cls, boolean includeStudents) {
        ClassVO vo = new ClassVO();
        BeanUtils.copyProperties(cls, vo);
        // 教师信息
        SysUser teacher = sysUserMapper.selectById(cls.getTeacherId());
        if (teacher != null) {
            vo.setTeacherName(teacher.getRealName());
        }
        // 学生列表（批量加载）
        if (includeStudents) {
            List<UserClass> ucs = userClassMapper.selectList(
                    new LambdaQueryWrapper<UserClass>().eq(UserClass::getClassId, cls.getId()));
            if (!ucs.isEmpty()) {
                List<Long> studentIds = ucs.stream()
                        .map(UserClass::getUserId).collect(Collectors.toList());
                Map<Long, SysUser> studentMap = sysUserMapper.selectBatchIds(studentIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, s -> s));
                List<UserVO> students = studentIds.stream()
                        .filter(studentMap::containsKey)
                        .map(id -> {
                            SysUser stu = studentMap.get(id);
                            UserVO uvo = new UserVO();
                            BeanUtils.copyProperties(stu, uvo);
                            return uvo;
                        }).collect(Collectors.toList());
                vo.setStudents(students);
            } else {
                vo.setStudents(new ArrayList<>());
            }
        }
        return vo;
    }
}