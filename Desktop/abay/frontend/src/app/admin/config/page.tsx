import { LlmConfigForm } from '@/components/admin/LlmConfigForm';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Brain } from 'lucide-react';

export default function AdminConfigPage() {
  return (
    <div className="space-y-6">
      <h2 className="font-serif text-xl font-semibold">LLM Configuration</h2>
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Brain className="h-5 w-5 text-indigo-400" />
            Language Model Settings
          </CardTitle>
          <CardDescription>
            Configure the AI provider, model, and parameters. Changes apply immediately.
          </CardDescription>
        </CardHeader>
        <CardContent>
          <LlmConfigForm />
        </CardContent>
      </Card>
    </div>
  );
}
