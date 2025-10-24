import com.baomidou.mybatisplus.core.exceptions.MybatisPlusException;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Map;
import java.util.Scanner;

public class CodeGenerator {
    public static String scanner(String tip) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("请输入" + tip + "：");
        if (scanner.hasNext()) {
            String ipt = scanner.next();
            if (StringUtils.isNotBlank(ipt)) {
                return ipt;
            }
        }

        throw new MybatisPlusException("请输入正确的" + tip + "！");
    }

    public static void main(String[] args) {
        String projectPath = System.getProperty("user.dir");
        String commonPath = projectPath + "/common/common-core";
        String packagePath = projectPath + "/" + scanner("包路径，用/分割，相对于主目录");
        String packageName = scanner("包名(com.mall)");
        FastAutoGenerator.create("jdbc:mysql://ubuntu3:23306/mall?useUnicode=true&useSSL=false&characterEncoding=utf8", "root", "123456")
                .globalConfig((builder) -> builder.author("amd")
                        .outputDir(packagePath + "/src/main/java")
                        .disableOpenDir()
                        .enableSwagger())
                .packageConfig((builder) -> builder.parent(packageName)
                        .mapper("mapper")
                        .entity("entity")
                        .service("service")
                        .serviceImpl("service.impl")
                        .controller("controller")
                        .pathInfo(Map.of(OutputFile.xml, packagePath + "/src/main/resources/mapper")))
                .strategyConfig((builder) -> builder.addInclude(scanner("表名，多个英文逗号分割")
                        .split(","))
                        .addTablePrefix(new String[]{"t_"})
                        .entityBuilder()
                        .enableLombok()
                        .naming(NamingStrategy.underline_to_camel)
                        .columnNaming(NamingStrategy.underline_to_camel)
                        .javaTemplate("/templates/entity.java")
                        .enableFileOverride()
                        .controllerBuilder()
                        .enableRestStyle()
                        .enableHyphenStyle()
                        .template("/templates/controller.java")
                        .enableFileOverride())
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}
