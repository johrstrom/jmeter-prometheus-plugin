/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed  under the  License is distributed on an "AS IS" BASIS,
 * WITHOUT  WARRANTIES OR CONDITIONS  OF ANY KIND, either  express  or
 * implied.
 *
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.github.johrstrom.listener.gui;


import com.github.johrstrom.collector.BaseCollectorConfig;
import com.github.johrstrom.collector.CollectorElement;
import com.github.johrstrom.listener.ListenerCollectorConfig;
import com.github.johrstrom.listener.PrometheusListener;
import org.apache.jmeter.testelement.TestElement;
import org.apache.jmeter.visualizers.gui.AbstractListenerGui;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;


/**
 * The GUI class for the Prometheus Listener.
 * <p>
 * Currently, all configurations are done through properties files so this class
 * shows nothing visually other than comments.
 *
 * @author Jeff Ohrstrom
 */
public class PrometheusListenerGui extends AbstractListenerGui {


	private static final long serialVersionUID = 4984653136457108054L;

	private ListenerCollectorTable table = new ListenerCollectorTable();
	private Logger log = LoggerFactory.getLogger(PrometheusListenerGui.class);

    private JCheckBox sendToPushGatewayCheckBox;
    private JTextField jobNameField;
    private JTextField pushGatewayHostField;
    private JTextField intervalField;

	public PrometheusListenerGui() {
		super();
		log.debug("making a new listener gui: {}", this.toString());
		init();
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.apache.jmeter.gui.JMeterGUIComponent#getLabelResource()
	 */
	@Override
	public String getLabelResource() {
		return getClass().getCanonicalName();
	}


	@Override
	protected PrometheusListenerGui clone() throws CloneNotSupportedException {
		return new PrometheusListenerGui();
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.apache.jmeter.gui.AbstractJMeterGuiComponent#getStaticLabel()
	 */
	@Override
	public String getStaticLabel() {
		return "Prometheus Listener";
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see org.apache.jmeter.gui.AbstractJMeterGuiComponent#getName()
	 */
	@Override
	public String getName() {
		return super.getName() == null ? this.getStaticLabel() : super.getName();
	}

	@SuppressWarnings("unchecked")
	@Override
	public void configure(TestElement ele) {
		super.configure(ele);
		if (ele instanceof CollectorElement<?>) {
			try {
				this.table.populateTable((CollectorElement<ListenerCollectorConfig>) ele);
			} catch (Exception e) {
				log.error("didn't modify test element because {}. {}", e.getClass(), e.getMessage());
			}
		}

		//ele.getName() == null ? this.setName(ele.getName()) : this.setName(getStaticLabel());;
		this.setName(ele.getName() == null ? getStaticLabel() : ele.getName());
		this.setComment(ele.getComment() == null ? "" : ele.getComment());


        String jobName = ele.getPropertyAsString("jobName");
        String pushGatewayHost = ele.getPropertyAsString("pushGatewayHost");
        String interval = ele.getPropertyAsString("interval");
        String sendToPushGateway = ele.getPropertyAsString("sendToPushGateway");

        sendToPushGatewayCheckBox.setSelected("true".equals(sendToPushGateway));
        jobNameField.setText(jobName);
        pushGatewayHostField.setText(pushGatewayHost);
        intervalField.setText(interval);
        updatePushGatewayFieldsState();
	}

	@Override
	public TestElement createTestElement() {
		PrometheusListener listener = new PrometheusListener();

        setPushGatewayProperties(listener);

		listener.setProperty(TestElement.GUI_CLASS, PrometheusListenerGui.class.getName());
		listener.setProperty(TestElement.TEST_CLASS, PrometheusListener.class.getName());
		this.modifyTestElement(listener);
		listener.setCollectorConfigs(defaultCollectors());
		return listener;
	}

    private void init() {
        this.setLayout(new BorderLayout(0, 10)); // Aumentei o espaçamento vertical
        this.add(makeTitlePanel(), BorderLayout.NORTH);

        sendToPushGatewayCheckBox = new JCheckBox("Enviar para Pushgateway?");
        sendToPushGatewayCheckBox.addActionListener(e -> updatePushGatewayFieldsState());

        jobNameField = new JTextField(20);
        pushGatewayHostField = new JTextField(20);
        intervalField = new JTextField(10);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        JPanel pushGatewayPanel = new JPanel();
        pushGatewayPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        pushGatewayPanel.add(sendToPushGatewayCheckBox, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        pushGatewayPanel.add(new JLabel("Job Name:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        pushGatewayPanel.add(jobNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        pushGatewayPanel.add(new JLabel("Pushgateway Host:"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        pushGatewayPanel.add(pushGatewayHostField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        pushGatewayPanel.add(new JLabel("Interval (em segundos):"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        pushGatewayPanel.add(intervalField, gbc);

        mainPanel.add(pushGatewayPanel);
        mainPanel.add(new JScrollPane(table));

        add(mainPanel, BorderLayout.CENTER);

        updatePushGatewayFieldsState();
    }


    private void updatePushGatewayFieldsState() {
        boolean isEnabled = sendToPushGatewayCheckBox.isSelected();
        jobNameField.setEnabled(isEnabled);
        pushGatewayHostField.setEnabled(isEnabled);
        intervalField.setEnabled(isEnabled);
    }

    @Override
	public void modifyTestElement(TestElement ele) {
		if (!(ele instanceof CollectorElement)) {
			return;
		}

		@SuppressWarnings("unchecked")
		CollectorElement<ListenerCollectorConfig> config = (CollectorElement<ListenerCollectorConfig>) ele;
		List<ListenerCollectorConfig> collectors = this.table.getRowsAsCollectors();
		config.setCollectorConfigs(collectors);

		config.setName(this.getName());
		config.setComment(this.getComment());

        setPushGatewayProperties(ele);
    }

    private void setPushGatewayProperties(TestElement ele) {
        ele.setProperty("sendToPushGateway", sendToPushGatewayCheckBox.isSelected());
        if (sendToPushGatewayCheckBox.isSelected()) {
            ele.setProperty("jobName", jobNameField.getText());
            ele.setProperty("pushGatewayHost", pushGatewayHostField.getText());
            ele.setProperty("interval", intervalField.getText());
        } else {
            ele.setProperty("jobName", "");
            ele.setProperty("pushGatewayHost", "");
            ele.setProperty("interval", "");
        }
    }

    @Override
	public void clearGui() {
		super.clearGui();
		this.table.clearModelData();

        jobNameField.setText("");
        pushGatewayHostField.setText("");
        intervalField.setText("");
        sendToPushGatewayCheckBox.setSelected(false);
        updatePushGatewayFieldsState();
	}


	private List<ListenerCollectorConfig> defaultCollectors() {
		List<ListenerCollectorConfig> collectors = new ArrayList<>();
		collectors.add(buildResponseTimeCollector());
		collectors.add(buildSuccessRatioCollector());
		return collectors;
	}

	private ListenerCollectorConfig buildSuccessRatioCollector() {
		BaseCollectorConfig cfg = new BaseCollectorConfig();
		cfg.setMetricName("Ratio");
		cfg.setHelp("Success and failure ratio");
		cfg.setLabels("label,code");
		cfg.setType(BaseCollectorConfig.JMeterCollectorType.SUCCESS_RATIO.toString());
		ListenerCollectorConfig listenerCfg = new ListenerCollectorConfig(cfg);
		listenerCfg.setListenTo(ListenerCollectorConfig.SAMPLES.toString());
		listenerCfg.setMeasuring(ListenerCollectorConfig.Measurable.SuccessRatio.toString());
		return listenerCfg;
	}

	private ListenerCollectorConfig buildResponseTimeCollector() {
		BaseCollectorConfig cfg = new BaseCollectorConfig();
		cfg.setMetricName("ResponseTime");
		cfg.setHelp("Sampler Response Time");
		cfg.setLabels("label,code");
		cfg.setType(BaseCollectorConfig.JMeterCollectorType.SUMMARY.toString());
		cfg.setQuantileOrBucket("0.75,0.5|0.95,0.1|0.99,0.01;60");
		ListenerCollectorConfig listenerCfg = new ListenerCollectorConfig(cfg);
		listenerCfg.setListenTo(ListenerCollectorConfig.SAMPLES.toString());
		listenerCfg.setMeasuring(ListenerCollectorConfig.Measurable.ResponseTime.toString());
		return listenerCfg;
	}

}
