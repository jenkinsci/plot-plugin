package hudson.plugins.plot;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition;
import org.jenkinsci.plugins.workflow.job.WorkflowJob;
import org.jenkinsci.plugins.workflow.job.WorkflowRun;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.Issue;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class PlotBuilderTest {

    @Test
    void testWithMinimalPipelineArgs(JenkinsRule r) throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "projectUnderTest");
        p.setDefinition(new CpsFlowDefinition("""
                        node { \s
                            plot csvFileName: 'plot-minimal.csv',
                               group: 'My Data',
                               style: 'line'
                        }""", true));
        r.buildAndAssertSuccess(p);
    }

    @Test
    void testWithXML(JenkinsRule r) throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "projectUnderTest");
        p.setDefinition(new CpsFlowDefinition("""
                        node { \s
                            def content = '<my_data>'
                            content += '<test value1="123.456"/>'
                            content += '<test value2="321.654"/>'
                            content += '</my_data>'
                            writeFile file: 'data.xml', text: content
                            plot csvFileName: 'plot-xml.csv',
                               group: 'My Data',
                               title: 'Useful Title',
                               style: 'line',
                               yaxis: 'arbitrary',
                               xmlSeries: [
                                 [file: 'data.xml',
                                  nodeType: 'NODESET',
                                  xpath: 'my_data/test/@*']
                               ]
                        }""", true));
        r.buildAndAssertSuccess(p);
    }

    @Test
    void testWithCSV(JenkinsRule r) throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "projectUnderTest");
        p.setDefinition(new CpsFlowDefinition("""
                        node { \s
                            def content = 'Avg,Median,90,min,max,samples,errors,error %'
                            content += '515.33,196,1117,2,16550,97560,360,0.37'
                            writeFile file: 'data.csv', text: content
                            plot csvFileName: 'plot-csv.csv',
                               group: 'My Data',
                               title: 'Useful Title',
                               style: 'line',
                               yaxis: 'arbitrary',
                               csvSeries: [[file: 'data.csv']]
                        }""", true));
        r.buildAndAssertSuccess(p);
    }

    @Test
    void testWithProperties(JenkinsRule r) throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "projectUnderTest");
        p.setDefinition(new CpsFlowDefinition("""
                        node { \s
                            def content = 'YVALUE=1'
                            writeFile file: 'data.properties', text: content
                            plot csvFileName: 'plot-properties.csv',
                               group: 'My Data',
                               title: 'Useful Title',
                               style: 'line',
                               yaxis: 'arbitrary',
                               propertiesSeries: [
                                 [file: 'data.properties',
                                  label: 'My Label']
                               ]
                        }""", true));
        r.buildAndAssertSuccess(p);
    }

    @Issue("JENKINS-72216")
    @Test
    void testWithUseDisplayNamePipelineOption(JenkinsRule r) throws Exception {
        WorkflowJob p = r.createProject(WorkflowJob.class, "pipelineDisplayName");
        p.setDefinition(new CpsFlowDefinition("""
                        node {
                            writeFile file: 'data.properties', text: 'YVALUE=7'
                            plot csvFileName: 'plot-display-name.csv',
                               group: 'My Data',
                               title: 'Display Name Plot',
                               style: 'line',
                               useDisplayName: true,
                               propertiesSeries: [[file: 'data.properties', label: 'My Label']]
                        }""", true));
        WorkflowRun build = r.buildAndAssertSuccess(p);
        build.setDisplayName("Pipe-v1");
        String map = r.createWebClient()
                .goTo(p.getUrl() + "plot/getPlotMap?index=0&width=750&height=450", null)
                .getWebResponse()
                .getContentAsString();
        assertTrue(map.contains("Pipe-v1: 7"), "Expected pipeline displayName in chart map, got: " + map);
    }
}
