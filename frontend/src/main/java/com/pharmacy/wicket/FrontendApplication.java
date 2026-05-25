package com.pharmacy.wicket;
import org.apache.wicket.protocol.http.WicketFilter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
@SpringBootApplication
public class FrontendApplication {
    public static void main(String[] args) { SpringApplication.run(FrontendApplication.class, args); }
    @Bean
    public FilterRegistrationBean<WicketFilter> wicketFilter() {
        FilterRegistrationBean<WicketFilter> reg = new FilterRegistrationBean<>();
        WicketFilter filter = new WicketFilter();
        filter.setFilterPath("/");
        reg.setFilter(filter);
        reg.addInitParameter("applicationFactoryClassName","org.apache.wicket.spring.SpringWebApplicationFactory");
        reg.addInitParameter("applicationBean","pharmacyWicketApp");
        reg.addInitParameter(WicketFilter.FILTER_MAPPING_PARAM,"/*");
        reg.addUrlPatterns("/*");
        reg.setOrder(1);
        return reg;
    }
}
