package com.example.medicalappointment.prompts;

import com.example.medicalappointment.model.IntentData;

public interface IntentClassifier {
    IntentData classify(String userPrompt);
}
