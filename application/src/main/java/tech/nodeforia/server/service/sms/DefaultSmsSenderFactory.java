// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sms;

import org.springframework.stereotype.Component;
import tech.nodeforia.rule.engine.api.sms.SmsSender;
import tech.nodeforia.rule.engine.api.sms.SmsSenderFactory;
import tech.nodeforia.server.common.data.sms.config.AwsSnsSmsProviderConfiguration;
import tech.nodeforia.server.common.data.sms.config.SmppSmsProviderConfiguration;
import tech.nodeforia.server.common.data.sms.config.SmsProviderConfiguration;
import tech.nodeforia.server.common.data.sms.config.TwilioSmsProviderConfiguration;
import tech.nodeforia.server.service.sms.aws.AwsSmsSender;
import tech.nodeforia.server.service.sms.smpp.SmppSmsSender;
import tech.nodeforia.server.service.sms.twilio.TwilioSmsSender;

@Component
public class DefaultSmsSenderFactory implements SmsSenderFactory {

    @Override
    public SmsSender createSmsSender(SmsProviderConfiguration config) {
        return switch (config.getType()) {
            case AWS_SNS -> new AwsSmsSender((AwsSnsSmsProviderConfiguration) config);
            case TWILIO -> new TwilioSmsSender((TwilioSmsProviderConfiguration) config);
            case SMPP -> new SmppSmsSender((SmppSmsProviderConfiguration) config);
            default -> throw new RuntimeException("Unknown SMS provider type " + config.getType());
        };
    }

}
