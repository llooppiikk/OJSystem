package com.oj_system;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.Key;

@Config.Sources({"classpath:application.properties"})
public interface PropertiesConfig extends Config {
    String baseUrl();
    // 数据库连接（用于测试数据清理）
    @Key("db.url")
    String dbUrl();
    @Key("db.username")
    String dbUsername();
    @Key("db.password")
    String dbPassword();
    //#AdminAuthController
    String adminAuth();

    String curdOfRole();

    String getPermissions();

    String addPermissionToRole();

    String addRoleToUser();

    String searchUsers();

    String removeRoleFromUser();

    String getRolePermissions();

    String getRoleUsers();
    //AdminContestController
    String adminContest();
    @DefaultValue("")
    String createContest();

    String adminGetContest();
    @DefaultValue("")
    String updateContest();

    String deleteContest();

    String addProblemToContest();

    String removeProblemFromContest();
    //AdminProblemController
    String adminProblem();

    String list();
    String addProblem();
    String update();
    String delete();
    String addTagToProblem();
    String deleteTagFromProblem();
    String addTestCase();
    String deleteTestCase();
    String listTags();
    String addTag();
    String deleteTag();
    //AuthController
    String userAuth();
    String sendEmailCode();
    String register();
    String login();
    String loginByEmail();
    String updatePsw();
    String updatePswByEmail();
    String logout();

    //ContestController
    String userContest();
    String getContest();
    String getContestDetail();
    String registerContest();
    String getContestProblems();
    String submitInContest();
    String getRanking();
    String getMyRemainingTime();
    //JudgeController
    String userJudge();
    String submitCode();
    String getSubmissionInfo();
    String getSubmissions();
    String testSample();
    //ProblemController
    String userProblem();
    String problemList();
    String getProblemInfo();
    String getTestCases();
    //UserController
    String user();
    String findUserInfo();
    String updateEmail();
    String updateAvater();
}
