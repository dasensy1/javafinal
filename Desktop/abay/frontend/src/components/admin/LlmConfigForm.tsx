'use client';

import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useMutation } from '@tanstack/react-query';
import { adminApi } from '@/lib/api/admin';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { toast } from 'sonner';
import { Loader2, Save } from 'lucide-react';

const schema = z.object({
  provider: z.enum(['openai', 'ollama']),
  model: z.string().min(1, 'Model is required'),
  temperature: z.number().min(0).max(2).default(0.7),
  maxTokens: z.number().int().min(100).max(8000).default(1000),
  apiKey: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

export function LlmConfigForm() {
  const { register, handleSubmit, control, watch, formState: { errors } } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { provider: 'openai', model: 'gpt-4o-mini', temperature: 0.7, maxTokens: 1000 },
  });

  const provider = watch('provider');

  const update = useMutation({
    mutationFn: (data: FormValues) => adminApi.updateLlmConfig(data),
    onSuccess: () => toast.success('LLM configuration updated'),
    onError: () => toast.error('Failed to update LLM config'),
  });

  const modelOptions = provider === 'openai'
    ? ['gpt-4o', 'gpt-4o-mini', 'gpt-4-turbo', 'gpt-3.5-turbo']
    : ['llama3.2', 'llama3.1', 'mistral', 'codellama', 'phi3'];

  return (
    <form onSubmit={handleSubmit((v) => update.mutate(v))} className="space-y-6">
      <div className="grid grid-cols-2 gap-4">
        <div className="space-y-2">
          <Label>Provider</Label>
          <Controller
            name="provider"
            control={control}
            render={({ field }) => (
              <Select onValueChange={field.onChange} defaultValue={field.value}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="openai">OpenAI</SelectItem>
                  <SelectItem value="ollama">Ollama (local)</SelectItem>
                </SelectContent>
              </Select>
            )}
          />
        </div>

        <div className="space-y-2">
          <Label>Model</Label>
          <Controller
            name="model"
            control={control}
            render={({ field }) => (
              <Select onValueChange={field.onChange} defaultValue={field.value}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {modelOptions.map((m) => (
                    <SelectItem key={m} value={m}>{m}</SelectItem>
                  ))}
                </SelectContent>
              </Select>
            )}
          />
          {errors.model && <p className="text-xs text-destructive">{errors.model.message}</p>}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div className="space-y-2">
          <Label htmlFor="temperature">Temperature ({watch('temperature')})</Label>
          <input
            id="temperature"
            type="range"
            min="0"
            max="2"
            step="0.1"
            className="w-full accent-indigo-500"
            {...register('temperature', { valueAsNumber: true })}
          />
          <div className="flex justify-between text-xs text-muted-foreground">
            <span>Precise</span><span>Creative</span>
          </div>
        </div>

        <div className="space-y-2">
          <Label htmlFor="maxTokens">Max tokens</Label>
          <Input
            id="maxTokens"
            type="number"
            {...register('maxTokens', { valueAsNumber: true })}
          />
          {errors.maxTokens && <p className="text-xs text-destructive">{errors.maxTokens.message}</p>}
        </div>
      </div>

      {provider === 'openai' && (
        <div className="space-y-2">
          <Label htmlFor="apiKey">API Key (leave blank to keep current)</Label>
          <Input
            id="apiKey"
            type="password"
            placeholder="sk-..."
            {...register('apiKey')}
          />
        </div>
      )}

      <Button type="submit" disabled={update.isPending} className="gap-2">
        {update.isPending ? <Loader2 className="h-4 w-4 animate-spin" /> : <Save className="h-4 w-4" />}
        Save configuration
      </Button>
    </form>
  );
}
