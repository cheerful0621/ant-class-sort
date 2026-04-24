package com.ant.service.impl;

import com.ant.antalgorithm.core.Ant;
import com.ant.antalgorithm.core.AntColonyConfig;
import com.ant.antalgorithm.core.PheromoneMatrix;
import com.ant.antalgorithm.model.*;
import com.ant.antalgorithm.model.Class;
import com.ant.context.BaseContext;
import com.ant.dto.AdminTimetableDTO;
import com.ant.dto.SortClassDTO;
import com.ant.dto.SortClassPageQueryDTO;
import com.ant.entity.ClassCourseSchedule;
import com.ant.entity.Classes;
import com.ant.entity.CourseSchedule;
import com.ant.entity.ScheduleRecord;
import com.ant.mapper.*;
import com.ant.result.PageResult;
import com.ant.result.Result;
import com.ant.service.SortClassService;
import com.ant.vo.ScheduleRecordVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class SortClassServiceimpl implements SortClassService {

    @Autowired
    private ClassesMapper classesmapper;
    @Autowired
    private ClassroomMapper classroomMapper;
    @Autowired
    private TeacherMapper teacherMapper;
    @Autowired
    private MajorMapper majorMapper;
    @Autowired
    private CollegesMapper collegesMapper;
    @Autowired
    private ScheduleRecordMapper scheduleRecordMapper;

    @Autowired
    private CourseScheduleMapper courseScheduleMapper;

    @Autowired
    private ClassCourseScheduleMapper classCourseScheduleMapper;

    @Override
    @Transactional//事务
    public void sort(SortClassDTO sortClassDTO) {
        //数据准备
        Long majorId = sortClassDTO.getMajorId();
//        目标：String[][] courses = {
//                {"Java程序设计", "张三", "1"},
//                {"数据结构", "李四", "1"},
//                {"算法分析", "王五", "1"},
//                {"数据库原理", "赵六", "1"},
//                {"计算机网络", "钱七", "1"},
//                {"体育", "孙八", "0"},
//                {"英语", "周九", "0"},
//                {"高等数学", "吴十", "0"}
//        };
        String[][] courses = createCourses(sortClassDTO.getClasses());

        Map<String,Classes> classMap = createMap(sortClassDTO.getClasses());


        List<Class> classes = createTestClasses(majorId);
        List<CourseTask> tasks = createTestTasks(classes, courses, sortClassDTO.getClasses());
        List<ClassroomInfo> classrooms = classroomMapper.getClassrooms();
        List<TimeSlot> timeSlots = createTimeSlots();


        AntColonyConfig config = AntColonyConfig.balancedConfig();

        PheromoneMatrix pheromoneMatrix = new PheromoneMatrix(Ant.countExpandedTaskCount(tasks), timeSlots);

        // 创建并运行所有蚂蚁
        List<Ant> allAnts = new ArrayList<>();
        for (int i = 0; i < config.getAntCount(); i++) {
            Ant ant = new Ant(i, config, pheromoneMatrix);
            ant.constructSolution(tasks, classrooms, timeSlots);
            allAnts.add(ant);
        }

        // 找到最优解：优先节数最多，其次适应度
        Ant bestAnt = allAnts.stream()
                .max(Comparator
                        .comparingInt(Ant::getScheduledCount)
                        .thenComparingDouble(Ant::getFitness))
                .orElse(allAnts.get(0));

        // 6. 按班级打印课表（两个班共享同一上课班课表）
        ScheduleRecord scheduleRecord = new ScheduleRecord();
        scheduleRecord.setName(sortClassDTO.getRaskName());
        scheduleRecord.setClassTime(sortClassDTO.getClassTime());
        scheduleRecord.setCollegeId(sortClassDTO.getCollegesId());
        scheduleRecord.setCollegeName(collegesMapper.getNameById(sortClassDTO.getCollegesId()));
        scheduleRecord.setMajorId(majorId);
        scheduleRecord.setMajorName(majorMapper.getNameById(majorId));
        scheduleRecord.setCreatedId(BaseContext.getCurrentId());
        LocalDateTime now = LocalDateTime.now();
        scheduleRecord.setCreatedAt(now);

        scheduleRecordMapper.insert(scheduleRecord);

        Map<Long, List<CourseSchedule>> longListMap = printTimetablesByClass(bestAnt.getPath(), classes, scheduleRecord.getId().longValue(), classMap);

        for(Long key : longListMap.keySet()){
            for(CourseSchedule courseSchedule : longListMap.get(key)) {
                courseScheduleMapper.insert(courseSchedule);
                ClassCourseSchedule classCourseSchedule = new ClassCourseSchedule();
                classCourseSchedule.setClassId( key);
                classCourseSchedule.setCourseScheduleId(courseSchedule.getId());
                classCourseSchedule.setCreatedAt(LocalDateTime.now());
                classCourseSchedule.setUpdatedAt(LocalDateTime.now());
                classCourseScheduleMapper.insert(classCourseSchedule);
            }
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        scheduleRecordMapper.delete(id);
        List<Long> CSIds = courseScheduleMapper.getbyScheduleRecordId(id);
        for(Long CSId : CSIds){
            courseScheduleMapper.delete(CSId);
            classCourseScheduleMapper.delete(CSId);
        }

    }

    @Override
    public PageResult page(SortClassPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(),queryDTO.getPageSize());
        Page<ScheduleRecordVO> page = scheduleRecordMapper.pageQuery(queryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }

    @Override
    public Result<List<CourseSchedule>> timetable(AdminTimetableDTO adminTimetableDTO) {
        List<Long> courseIds = classCourseScheduleMapper.getCourseIds(adminTimetableDTO.getClassId());
        log.info("查询课程id：{}", courseIds);
        List<CourseSchedule> courses =new ArrayList<>();
        for(Long courseId: courseIds){
            CourseSchedule course = courseScheduleMapper.getCoursebyscheduleRecordId(courseId, adminTimetableDTO.getScheduleRecordId());
            courses.add(course);
        }
        return Result.success(courses);
    }









    private Map<String,Classes> createMap(List<Classes> classes) {
        Map<String,Classes> classMap = new HashMap<>();
        for (Classes clazz : classes) {
            classMap.put(clazz.getClassName(), clazz);
        }
        return classMap;
    }


    private String[][] createCourses(List<Classes> classes) {
        String[][] courses = new String[classes.size()][4];
        for (int i = 0; i < classes.size(); i++) {
            courses[i][0] = classes.get(i).getClassName();
            courses[i][1] = teacherMapper.getById(classes.get(i).getTeacherId().longValue()).getName();
            courses[i][2] = classes.get(i).getClassRoomType().toString();
            courses[i][3] = classes.get(i).getWeeklySessions().toString();
        }
        return courses;
    }


    private Map<Long,List<CourseSchedule>> printTimetablesByClass(List<ScheduleResult> scheduleResults, List<Class> classes,Long id,Map<String,Classes> classMap) {
        Map<String, List<ScheduleResult>> schedulesByTeachingClass = new TreeMap<>();
        for (ScheduleResult result : scheduleResults) {
            String className = result.getCourseTask().getClassName();
            schedulesByTeachingClass.computeIfAbsent(className, k -> new ArrayList<>()).add(result);
        }

        List<List<Class>> teachingGroups = buildTeachingGroups(classes, 2);
        System.out.println("【步骤6】按班级输出课表（两班一个上课班）:");
        //班级对应课程map
        Map<Long,List<CourseSchedule>> courseSchedulesMap = new HashMap<>();

        for (List<Class> group : teachingGroups) {
            String teachingClassName = buildTeachingClassName(group);
            List<ScheduleResult> groupSchedules = schedulesByTeachingClass.getOrDefault(teachingClassName, new ArrayList<>());
            groupSchedules.sort(Comparator
                    .comparing((ScheduleResult r) -> r.getTimeSlot().getWeekDay())
                    .thenComparing(r -> r.getTimeSlot().getTimeSlot()));
            for (Class clazz : group) {

                List<CourseSchedule> courseSchedules = new ArrayList<>();
                for (ScheduleResult schedule : groupSchedules) {

                    CourseTask task = schedule.getCourseTask();
                    TimeSlot slot = schedule.getTimeSlot();
                    ClassroomInfo room = schedule.getClassroom();
                    Classes classes1 = classMap.get(task.getCourseName());

                    CourseSchedule courseSchedule = new CourseSchedule();
                    courseSchedule.setCourseName(task.getCourseName());
                    courseSchedule.setWeekDay(slot.getWeekDay());
                    courseSchedule.setTimeSlot(slot.getTimeSlot());
                    courseSchedule.setRoomId(room.getId());
                    courseSchedule.setRoomName(room.getClassroomName());
                    courseSchedule.setTeacherId(classes1.getTeacherId().longValue());
                    courseSchedule.setTeacherName(task.getTeacherName());
                    courseSchedule.setAssessmentType(classes1.getTestType()?1:0);
                    courseSchedule.setStartWeek(classes1.getStartWeek());
                    courseSchedule.setEndWeek(classes1.getEndWeek());
                    courseSchedule.setScheduleRecordId(id);
                    courseSchedules.add(courseSchedule);
                }

                courseSchedulesMap.put(clazz.getId(),courseSchedules);
            }
        }
        return courseSchedulesMap;
    }


    private static List<TimeSlot> createTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        for (int day = 1; day <= 5; day++) {
            for (int slot = 1; slot <= 5; slot++) {
                slots.add(new TimeSlot(day, slot));
            }
        }
        return slots;
    }

    private List<CourseTask> createTestTasks(List<Class> classes, String[][] courses, List<Classes> dtoClasses) {
        List<CourseTask> tasks = new ArrayList<>();
        long taskId = 1L;
        long courseId = 1L;

        // 两个行政班组成一个上课班，共享同一套课程任务
        List<List<Class>> teachingGroups = buildTeachingGroups(classes, 2);
        for (int groupIndex = 0; groupIndex < teachingGroups.size(); groupIndex++) {
            List<Class> group = teachingGroups.get(groupIndex);
            if (group.isEmpty()) {
                continue;
            }

            Long teachingClassId = 1000L + groupIndex;
            String teachingClassName = buildTeachingClassName(group);
            int totalStudents = group.size() * 40;

            for (int i = 0; i < courses.length; i++) {
                CourseTask task = new CourseTask();
                task.setTaskId(taskId++);
                task.setCourseId(courseId++);
                task.setCourseName(courses[i][0]);
                task.setClassId(teachingClassId);
                task.setClassName(teachingClassName);
                if (dtoClasses != null && i < dtoClasses.size() && dtoClasses.get(i).getTeacherId() != null) {
                    task.setTeacherId(dtoClasses.get(i).getTeacherId().longValue());
                } else {
                    task.setTeacherId((long) (i + 1));
                }
                task.setTeacherName(courses[i][1]);
                task.setRequiredClassroomType(Integer.parseInt(courses[i][2]));
                task.setStudentCount(totalStudents);
                task.setCredit(3.0);
                task.setCourseType(1);
                task.setWeeklySessions(Integer.parseInt(courses[i][3]));
                task.setPriority(100 - i * 5);
                task.setPreferMorning(false);
                tasks.add(task);
            }
        }
        return tasks;
    }

    private static List<List<Class>> buildTeachingGroups(List<Class> classes, int groupSize) {
        List<List<Class>> groups = new ArrayList<>();
        for (int i = 0; i < classes.size(); i += groupSize) {
            int end = Math.min(i + groupSize, classes.size());
            groups.add(new ArrayList<>(classes.subList(i, end)));
        }
        return groups;
    }

    private static String buildTeachingClassName(List<Class> group) {
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < group.size(); i++) {
            if (i > 0) {
                name.append("/");
            }
            name.append(group.get(i).getClassName());
        }
        return name.toString();
    }

    private List<Class> createTestClasses( Long majorId) {
        return classesmapper.getClasses(majorId);

    }
}
